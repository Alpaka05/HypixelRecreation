package net.swofty.type.garden.pest;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.garden.GardenCropRegistry;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.garden.config.GardenPlotDefinition;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.farming.HarvestFeast;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;
import net.swofty.type.skyblockgeneric.loottable.LootAnnouncement;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/** Pests take shape as soon as somebody enters their plot, and end up in the vacuum bag of whoever kills them. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class GardenPestHunt {
    private static final Map<ItemType, Double> VACUUM_RANGES = Map.of(
            ItemType.SKYMART_VACUUM, 5D,
            ItemType.SKYMART_TURBO_VACUUM, 7.5,
            ItemType.SKYMART_HYPER_VACUUM, 10D,
            ItemType.INFINI_VACUUM, 12.5);
    private static final long LONGEST_PULL_MS = 250;
    private static final double SPAWN_DISTANCE = 6;
    private static final double MATERIAL_CHANCE = 0.15;
    private static final double FIELD_MOUSE_MATERIAL_CHANCE = 0.3;

    private static final Map<GardenData.GardenPestState, PestEntity> ENTITIES = new ConcurrentHashMap<>();
    private static final Map<SkyBlockPlayer, Long> LAST_PULLS = new ConcurrentHashMap<>();

    static void tick(List<SkyBlockPlayer> viewers) {
        SkyBlockPlayer primary = viewers.getFirst();
        List<GardenData.GardenPestState> active = List.copyOf(GardenGuiSupport.pests(primary).getActivePests());
        ENTITIES.values().stream()
                .filter(entity -> entity.getInstance() == primary.getInstance() && !active.contains(entity.getState()))
                .forEach(PestEntity::remove);
        for (GardenData.GardenPestState pest : active) {
            PestEntity entity = ENTITIES.get(pest);
            if (entity != null && !entity.isRemoved()) {
                entity.wander();
                continue;
            }
            viewers.stream().filter(viewer -> pest.getPlotId().equals(plotOf(viewer))).findFirst()
                    .ifPresent(viewer -> spawn(pest, viewer));
        }
    }

    static void cleanUp() {
        ENTITIES.values().removeIf(PestEntity::isRemoved);
        LAST_PULLS.keySet().removeIf(player -> !player.isOnline());
    }

    private static String plotOf(SkyBlockPlayer player) {
        SkyBlockGarden garden = GardenGuiSupport.garden(player);
        GardenPlotDefinition plot = garden == null ? null : garden.getPlotService().getPlotAt(player.getPosition());
        return plot == null ? "central" : plot.id();
    }

    private static void spawn(GardenData.GardenPestState pest, SkyBlockPlayer nearby) {
        Instance instance = nearby.getInstance();
        if (instance == null) return;
        Map<String, Object> definition = definition(pest);
        PestEntity entity = new PestEntity(pest, GardenConfigRegistry.getString(definition, "display_name", "Pest"),
                GardenConfigRegistry.getString(definition, "texture", ""));
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Pos position = nearby.getPosition().add(random.nextDouble(-SPAWN_DISTANCE, SPAWN_DISTANCE), 1,
                random.nextDouble(-SPAWN_DISTANCE, SPAWN_DISTANCE));
        ENTITIES.put(pest, entity);
        entity.setInstance(instance, position);
    }

    private static Map<String, Object> definition(GardenData.GardenPestState pest) {
        return GardenServices.pests().getPests().stream()
                .filter(entry -> GardenConfigRegistry.getString(entry, "id", "").equals(pest.getPestId()))
                .findFirst().orElse(Map.of());
    }

    public static boolean isVacuum(@Nullable ItemType item) {
        return item != null && VACUUM_RANGES.containsKey(item);
    }

    /** Called again and again while the player holds the right mouse button, the damage of a vacuum is per second. */
    public static void vacuum(SkyBlockPlayer player, SkyBlockItem vacuum) {
        long now = System.currentTimeMillis();
        Long lastPull = LAST_PULLS.put(player, now);
        long pulled = lastPull == null ? LONGEST_PULL_MS : Math.min(LONGEST_PULL_MS, now - lastPull);
        double damage = player.getStatistics().mainHandStatistics(null, null).getOverall(ItemStatistic.DAMAGE)
                * ReforgeBonuses.pestDamageMultiplier(vacuum) * pulled / 1_000;
        double range = VACUUM_RANGES.get(vacuum.getAttributeHandler().getPotentialType());

        for (PestEntity pest : ENTITIES.values()) {
            if (pest.getInstance() != player.getInstance() || pest.getDistanceSquared(player) > range * range) continue;
            if (pest.vacuum(damage)) kill(player, pest, vacuum);
        }
    }

    private static void kill(SkyBlockPlayer player, PestEntity entity, SkyBlockItem vacuum) {
        GardenData.GardenPestState pest = entity.getState();
        ENTITIES.remove(pest);
        entity.remove();
        SkyBlockGenericLoader.getLoadedPlayers().stream().filter(member -> member.getInstance() == player.getInstance())
                .forEach(member -> GardenGuiSupport.pests(member).getActivePests().removeIf(active ->
                        active.getPestId().equals(pest.getPestId()) && active.getSpawnedAt() == pest.getSpawnedAt()));
        GardenData.GardenPestsData pests = GardenGuiSupport.pests(player);
        pests.setStoredPests(pests.getStoredPests() + 1);
        ReforgeBonuses.onPestKilled(player);
        player.getBestiaryData().increase("PEST_" + pest.getPestId(), 1);

        String crop = GardenConfigRegistry.getString(definition(pest), "crop", "");
        ItemStatistics statistics = player.getStatistics().allStatistics();
        for (PestDrops.Drop drop : PestDrops.roll(GardenConfigRegistry.getConfig("pest_drops.yml"), pest.getPestId(),
                fortune(statistics, crop) + ReforgeBonuses.pestFortune(vacuum), ThreadLocalRandom.current())) {
            award(player, entity, drop);
        }
        ItemType material = seasonalMaterial(pest, crop, statistics.getOverall(ItemStatistic.OVERBLOOM));
        if (material != null) award(player, entity, new PestDrops.Drop(material.name(), 1, true));
    }

    private static double fortune(ItemStatistics statistics, String crop) {
        GardenCropRegistry.CropContext context = GardenCropRegistry.fromMaterial(Material.fromKey(crop.toLowerCase()));
        return statistics.getOverall(ItemStatistic.FARMING_FORTUNE)
                + (context == null || context.specificFortune() == null ? 0 : statistics.getOverall(context.specificFortune()));
    }

    private static @Nullable ItemType seasonalMaterial(GardenData.GardenPestState pest, String crop, double overbloom) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double multiplier = 1 + overbloom / 100;
        if (pest.getPestId().equals("FIELD_MOUSE")) {
            List<ItemType> materials = HarvestFeast.materialsInSeason();
            return materials.isEmpty() || random.nextDouble() >= FIELD_MOUSE_MATERIAL_CHANCE * multiplier
                    ? null : materials.get(random.nextInt(materials.size()));
        }
        Material material = Material.fromKey(crop.toLowerCase());
        return material == null || random.nextDouble() >= MATERIAL_CHANCE * multiplier ? null : HarvestFeast.materialInSeason(material);
    }

    private static void award(SkyBlockPlayer player, PestEntity pest, PestDrops.Drop drop) {
        switch (drop.item()) {
            case "COINS" -> player.addCoins(drop.amount());
            case "FARMING_XP" -> player.getSkills().increase(player, SkillCategories.FARMING, (double) drop.amount());
            case "EXPERIENCE" -> player.addExperience(drop.amount());
            default -> {
                ItemType item = ItemType.get(drop.item());
                if (item == null) return;
                player.giveLoot(new SkyBlockItem(item, drop.amount()), drop.amount(), pest.getPosition());
                if (drop.rare()) {
                    LootAnnouncement.FARMING_RARE.announce(player, item.getDisplayName());
                } else {
                    player.sendMessage("<e>You received <a>{}x {} <e>for killing a <2>{}<e>!",
                            drop.amount(), item.getDisplayName(), pest.getPestName());
                }
            }
        }
    }
}
