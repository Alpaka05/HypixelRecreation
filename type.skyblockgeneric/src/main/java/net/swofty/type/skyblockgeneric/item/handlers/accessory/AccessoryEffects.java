package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.SeasonalAccessories.Season;
import net.minestom.server.tag.Tag;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.damage.Damage;
import java.util.concurrent.ThreadLocalRandom;
import java.util.List;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.item.Material;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.potion.TimedPotion;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ArmorDyeComponent;
import net.swofty.type.skyblockgeneric.item.components.AxeComponent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.skilltree.TreePowder;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import static net.swofty.commons.skyblock.item.ItemType.*;

/** What the active accessories of a player do beyond their flat statistics. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryEffects {
    private static final int TARANTULA_HITS = 10;
    private static final int CHARM_AMPLIFIER = 1;

    private static final List<Protection> PROTECTIONS = List.of(
            new Protection(MobType.UNDEAD, new Line(5, ZOMBIE_TALISMAN), new Line(10, ZOMBIE_RING), new Line(15, ZOMBIE_ARTIFACT)),
            new Protection(MobType.ARTHROPOD, new Line(5, SPIDER_TALISMAN), new Line(10, SPIDER_RING), new Line(15, SPIDER_ARTIFACT)),
            new Protection(MobType.ANIMAL, new Line(5, WOLF_TALISMAN), new Line(10, WOLF_RING), new Line(15, WOLF_ARTIFACT)),
            new Protection(MobType.WITHER, new Line(20, WITHER_ARTIFACT), new Line(25, WITHER_RELIC)));
    private static final Line[] SEA_CREATURE_PROTECTION = {
            new Line(5, SEA_CREATURE_TALISMAN), new Line(10, SEA_CREATURE_RING), new Line(15, SEA_CREATURE_ARTIFACT)};
    private static final Line[] FISHING_ROD_DAMAGE = {
            new Line(5, SPIKED_TALISMAN), new Line(10, SPIKED_RING), new Line(15, SPIKED_ATROCITY)};
    private static final Line[] AXE_DAMAGE = {
            new Line(5, RUNEBLADE_TALISMAN), new Line(10, RUNEBLADE_RING), new Line(15, RUNEBLADE_ARTIFACT)};
    private static final Line[] TENTH_HIT_DAMAGE = {new Line(10, TARANTULA_TALISMAN), new Line(15, TARANTULA_RING)};
    private static final Line[] POTION_DURATION = {
            new Line(10, POTION_AFFINITY_TALISMAN), new Line(25, RING_POTION_AFFINITY), new Line(50, ARTIFACT_POTION_AFFINITY)};
    private static final Line[] POISON_PROTECTION = {
            new Line(10, VACCINE_TALISMAN), new Line(25, VACCINE_RING), new Line(50, VACCINE_ARTIFACT)};
    private static final Line[] SHOP_DISCOUNT = {
            new Line(1, SHADY_RING), new Line(2, CROOKED_ARTIFACT), new Line(3, SEAL_OF_THE_FAMILY)};
    private static final Line[] COINS_PER_MOB_LEVEL = {
            new Line(0.5, SCAVENGER_TALISMAN), new Line(0.6, SCAVENGER_RING), new Line(0.75, SCAVENGER_ARTIFACT)};
    private static final Line[] CLASS_EXPERIENCE = {
            new Line(2, SCARFS_STUDIES), new Line(4, SCARFS_THESIS), new Line(6, SCARFS_GRIMOIRE)};
    private static final Line[] POTATO_MINION_SPEED = {new Line(5, POTATO_TALISMAN), new Line(10, POTATO_RING)};
    private static final Line[] MAGMATIC_MAGIC_FIND = {
            new Line(1, ODGERS_BRONZE_TOOTH), new Line(2, ODGERS_SILVER_TOOTH),
            new Line(3, ODGERS_GOLD_TOOTH), new Line(4, ODGERS_DIAMOND_TOOTH)};
    private static final Line[] SHARK_MAGIC_FIND = {
            new Line(1, RAGGEDY_SHARK_TOOTH_NECKLACE), new Line(2, DULL_SHARK_TOOTH_NECKLACE),
            new Line(3, HONED_SHARK_TOOTH_NECKLACE), new Line(4, SHARP_SHARK_TOOTH_NECKLACE),
            new Line(5, RAZOR_SHARP_SHARK_TOOTH_NECKLACE)};
    private static final Line[] FROG_MAGIC_FIND = {
            new Line(1, APPLICANT_STATEMENT), new Line(2, STUDENT_STUDIES), new Line(3, MASTER_THESIS), new Line(4, PHD_GRIMOIRE)};
    private static final Line[] INTELLIGENCE_PERCENT = {new Line(1, IQ_POINT), new Line(2, TWO_IQ_POINT)};
    private static final Line[] MASTER_MODE_PERCENT = {
            new Line(1, MASTER_SKULL_TIER_1), new Line(2, MASTER_SKULL_TIER_2), new Line(3, MASTER_SKULL_TIER_3),
            new Line(4, MASTER_SKULL_TIER_4), new Line(6, MASTER_SKULL_TIER_5), new Line(8, MASTER_SKULL_TIER_6),
            new Line(10, MASTER_SKULL_TIER_7)};
    private static final Line[] CROWD_DAMAGE = {new Line(1, BLUETOOTH_RING), new Line(2, BLUERTOOTH_RING)};
    private static final Line[] BAT_STATISTICS = {
            new Line(2, BAT_PERSON_TALISMAN), new Line(5, BAT_PERSON_RING), new Line(10, BAT_PERSON_ARTIFACT)};
    private static final Line[] KUUDRA_FOLLOWER_PROTECTION = {
            new Line(50, KUUDRA_FOLLOWER_ARTIFACT), new Line(65, KUUDRA_FOLLOWER_RELIC)};
    /** In percent, from one in a trillion up to one in a hundred. */
    private static final Line[] DOUBLE_DAMAGE_CHANCE = {
            new Line(1e-10, WEDDING_RING_0), new Line(1e-9, WEDDING_RING_1), new Line(1e-8, WEDDING_RING_2),
            new Line(1e-7, WEDDING_RING_3), new Line(1e-6, WEDDING_RING_4), new Line(1e-4, WEDDING_RING_5),
            new Line(1e-3, WEDDING_RING_6), new Line(1e-2, WEDDING_RING_7), new Line(0.1, WEDDING_RING_8),
            new Line(1, WEDDING_RING_9)};
    private static final Line[] VISITOR_COPPER = {
            new Line(1, GRATITUDE_TALISMAN), new Line(3, GRATITUDE_RING), new Line(5, GRATITUDE_ARTIFACT)};
    private static final Line[] VOTES = {
            new Line(3, VOTER_BADGE), new Line(6, VOTER_BADGE_VIP), new Line(9, VOTER_BADGE_ELITE), new Line(12, VOTER_BADGE_SUPREME)};
    private static final Line[] FISHING_SHARDS = {
            new Line(30, SMALL_FISH_BOWL), new Line(60, MEDIUM_FISH_BOWL), new Line(100, LARGE_FISH_BOWL)};
    private static final Line[] CHEST_QUALITY = {
            new Line(1, TREASURE_TALISMAN), new Line(2, TREASURE_RING), new Line(3, TREASURE_ARTIFACT)};
    private static final Line[] CHOCOLATE_PER_SECOND = {
            new Line(10, NIBBLE_CHOCOLATE_STICK), new Line(20, SMOOTH_CHOCOLATE_BAR), new Line(30, RICH_CHOCOLATE_CHUNK),
            new Line(40, GANACHE_CHOCOLATE_SLAB), new Line(50, PRESTIGE_CHOCOLATE_REALM)};
    private static final Line[] PET_EXPERIENCE = {
            new Line(0.2, BEASTMASTER_CREST_UNCOMMON), new Line(0.3, BEASTMASTER_CREST_RARE),
            new Line(0.4, BEASTMASTER_CREST_EPIC), new Line(0.5, BEASTMASTER_CREST_LEGENDARY)};
    private static final Line[] MUTATION_CHANCE = {
            new Line(5, BIOANALYSIS_TALISMAN), new Line(10, BIOANALYSIS_RING), new Line(15, BIOANALYSIS_ARTIFACT)};
    private static final Line[] CAKE_SOULS = {
            new Line(1, CENTURY_TALISMAN), new Line(2, CENTURY_RING), new Line(3, CENTURY_ARTIFACT)};
    private static final Line[] WEATHER = {
            new Line(5, POCKET_LIGHTNING_ROD), new Line(10, EXPOSED_POCKET_LIGHTNING_ROD),
            new Line(15, WEATHERED_POCKET_LIGHTNING_ROD), new Line(20, OXIDIZED_POCKET_LIGHTNING_ROD)};
    private static final Line[] AXE_THROW_COOLDOWN = {
            new Line(5, LUMBERJACK_TALISMAN), new Line(10, LUMBERJACK_RING), new Line(15, LUMBERJACK_ARTIFACT)};
    static final Line[] CONTEST_FORTUNE = {new Line(5, ANITA_TALISMAN), new Line(15, ANITA_RING), new Line(25, ANITA_ARTIFACT)};
    private static final double BUCKET_OF_DYE_MULTIPLIER = 1.01;
    private static final int CROWD_SIZE = 6;
    private static final double CRIMSON_ISLE_FIRE_PROTECTION = 0.8;
    private static final double AUTO_RECOMBOBULATOR_CHANCE = 1;
    private static final long DENTIST_COOLDOWN_MS = 20_000;
    private static final Tag<Long> DENTIST_READY_AT = Tag.Transient("vampire_dentist_ready_at");
    private static final Set<RegistryKey<DamageType>> FIRE =
            Set.of(DamageType.IN_FIRE, DamageType.ON_FIRE, DamageType.CAMPFIRE);

    private static final Set<RegionType> WOOD_AFFINITY_REGIONS = Set.of(
            RegionType.FOREST, RegionType.FORAGING_CAMP, RegionType.GRAVEYARD, RegionType.MOONGLADE_MARSH);

    public static double incomingDamageMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> active = active(player);
        double multiplier = 1;
        for (Protection protection : PROTECTIONS) {
            if (mob.getMobTypes().contains(protection.type())) multiplier *= 1 - best(active, protection.lines()) / 100;
        }
        if (mob instanceof SeaCreatureMob) multiplier *= 1 - best(active, SEA_CREATURE_PROTECTION) / 100;
        if (active.contains(NETHER_ARTIFACT)
                && (mob.getMobTypes().contains(MobType.INFERNAL) || isOn(ServerType.SKYBLOCK_CRIMSON_ISLE))) {
            multiplier *= 0.95;
        }
        if ("Kuudra Follower".equals(mob.getDisplayName())) multiplier *= 1 - best(active, KUUDRA_FOLLOWER_PROTECTION) / 100;
        return multiplier;
    }

    public static double outgoingDamageMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        Set<ItemType> active = active(player);
        double percent = 0;
        if (mob instanceof SeaCreatureMob && player.getItemInMainHand().material() == Material.FISHING_ROD) {
            percent += best(active, FISHING_ROD_DAMAGE);
        }
        if (mob.getMobTypes().contains(MobType.WOODLAND) && best(active, AXE_DAMAGE) > 0
                && new SkyBlockItem(player.getItemInMainHand()).hasComponent(AxeComponent.class)) {
            percent += best(active, AXE_DAMAGE);
        }
        boolean doubled = ThreadLocalRandom.current().nextDouble(100) < best(active, DOUBLE_DAMAGE_CHANCE);
        return (1 + percent / 100) * (doubled ? 2 : 1);
    }

    /** The Tarantula line strengthens every tenth hit on the same mob. */
    public static double meleeDamageMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        return mob.getHitsBy(player.getUuid()) % TARANTULA_HITS == TARANTULA_HITS - 1
                ? 1 + best(active(player), TENTH_HIT_DAMAGE) / 100 : 1;
    }

    public static double potionDurationMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), POTION_DURATION) / 100;
    }

    public static double poisonDamageMultiplier(SkyBlockPlayer player) {
        return 1 - best(active(player), POISON_PROTECTION) / 100;
    }

    public static double shopPriceMultiplier(SkyBlockPlayer player) {
        return 1 - best(active(player), SHOP_DISCOUNT) / 100;
    }

    public static double classExperienceMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), CLASS_EXPERIENCE) / 100;
    }

    public static double catacombsExperienceMultiplier(SkyBlockPlayer player) {
        return active(player).contains(CATACOMBS_EXPERT_RING) ? 1.1 : 1;
    }

    public static double chestQualityMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), CHEST_QUALITY) / 100;
    }

    public static double mutationChanceMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), MUTATION_CHANCE) / 100;
    }

    public static double petExperienceMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), PET_EXPERIENCE) / 100;
    }

    public static double shardChanceMultiplier(SkyBlockPlayer player, SkyBlockMob mob) {
        return mob instanceof SeaCreatureMob ? 1 + best(active(player), FISHING_SHARDS) / 100 : 1;
    }

    public static double axeThrowCooldownMultiplier(SkyBlockPlayer player) {
        return 1 - best(active(player), AXE_THROW_COOLDOWN) / 100;
    }

    public static double chocolatePerSecond(SkyBlockPlayer player) {
        return best(active(player), CHOCOLATE_PER_SECOND);
    }

    public static int commissionExperience(SkyBlockPlayer player) {
        return active(player).contains(KING_TALISMAN) ? 10 : 0;
    }

    /** The votes of a player who has {@code votes} without accessories. */
    public static int votes(SkyBlockPlayer player, int votes) {
        Set<ItemType> active = active(player);
        return (votes + (int) best(active, VOTES)) * (active.contains(ARTIFACT_OF_CONTROL) ? 2 : 1);
    }

    public static double cakeSoulMultiplier(SkyBlockPlayer player) {
        return 1 + best(active(player), CAKE_SOULS) / 100;
    }

    /** How much stronger the weather of an island is for the player. */
    public static double weatherMultiplier(SkyBlockPlayer player) {
        double mixin = ActiveEffectService.hasMixin(player, Mixin.BLIZZARD) ? Mixin.WEATHER_PERCENT : 0;
        return 1 + (best(active(player), WEATHER) + mixin) / 100;
    }

    public static double dropChanceMultiplier(SkyBlockPlayer player, ItemType drop) {
        return drop.name().endsWith("_DYE") && active(player).contains(BUCKET_OF_DYE) && isRareDye(drop)
                ? BUCKET_OF_DYE_MULTIPLIER : 1;
    }

    /** The dyes that color armor, unlike the vanilla ones. */
    public static boolean isRareDye(ItemType item) {
        return new SkyBlockItem(item).hasComponent(ArmorDyeComponent.class);
    }

    public static double visitorCopperMultiplier(SkyBlockPlayer player) {
        Set<ItemType> active = active(player);
        double percent = best(active, VISITOR_COPPER);
        if (active.contains(ATMOSPHERIC_FILTER) && SeasonalAccessories.season() == Season.WINTER) percent += 5;
        return 1 + percent / 100;
    }

    /** The talismans make immune, except on the Crimson Isle, where they only take a fifth off. */
    public static float reduceEnvironmentalDamage(SkyBlockPlayer player, Damage damage) {
        Set<ItemType> active = active(player);
        boolean isProtected = FIRE.contains(damage.getType()) && active.contains(FIRE_TALISMAN)
                || damage.getType() == DamageType.LAVA && active.contains(LAVA_TALISMAN);
        if (!isProtected) return damage.getAmount();
        return isOn(ServerType.SKYBLOCK_CRIMSON_ISLE) ? (float) (damage.getAmount() * CRIMSON_ISLE_FIRE_PROTECTION) : 0;
    }

    public static void onMeleeHit(SkyBlockPlayer player) {
        if (!active(player).contains(VAMPIRE_DENTIST_RELIC)) return;
        long now = System.currentTimeMillis();
        Long readyAt = player.getTag(DENTIST_READY_AT);
        if (readyAt != null && now < readyAt) return;
        player.setTag(DENTIST_READY_AT, now + DENTIST_COOLDOWN_MS);
        player.getStatistics().regenerate();
    }

    public static void recombobulateDrop(SkyBlockPlayer player, SkyBlockItem drop) {
        if (drop.getMaterial().maxStackSize() == 1 && active(player).contains(AUTO_RECOMBOBULATOR)
                && AnvilCombineRegistry.canRecombobulate(drop)
                && ThreadLocalRandom.current().nextDouble(100) < AUTO_RECOMBOBULATOR_CHANCE) {
            drop.getAttributeHandler().setRecombobulated(true);
        }
    }

    public static boolean smeltsOres(SkyBlockPlayer player) {
        return player != null && player.getStatistics().getActiveAccessoryItems().stream()
                .filter(item -> item.getAttributeHandler().getPotentialType() == SMELTING_TALISMAN)
                .anyMatch(AccessoryToggle::isEnabled);
    }

    public static double scavengedCoins(SkyBlockPlayer player, SkyBlockMob mob) {
        return best(active(player), COINS_PER_MOB_LEVEL) * mob.getLevel();
    }

    public static double minionSpeedPercentage(SkyBlockPlayer player, ItemType minion) {
        return minion == POTATO_MINION ? best(active(player), POTATO_MINION_SPEED) : 0;
    }

    public static double powderMultiplier(SkyBlockPlayer player, TreePowder powder) {
        Set<ItemType> active = active(player);
        double percent = switch (powder) {
            case MITHRIL -> best(active, new Line(2.5, POWDER_OF_ONE), new Line(5, POWDER_OF_THE_FEW),
                    new Line(7.5, POWDER_OF_THE_MANY), new Line(10, POWDER_OF_THE_PEOPLE));
            case GEMSTONE -> best(active, new Line(5, POWDER_OF_THE_FEW),
                    new Line(7.5, POWDER_OF_THE_MANY), new Line(10, POWDER_OF_THE_PEOPLE));
            case GLACITE -> best(active, new Line(7.5, POWDER_OF_THE_MANY), new Line(10, POWDER_OF_THE_PEOPLE));
            case FOREST_WHISPERS -> 0;
        };
        return 1 + percent / 100;
    }

    /** The charm grants level II, which tells its effect apart from that of potions and the Mushroom Armor. */
    public static void updateNightVision(SkyBlockPlayer player) {
        TimedPotion current = player.getEffect(PotionEffect.NIGHT_VISION);
        boolean charmed = current != null && current.potion().amplifier() == CHARM_AMPLIFIER;
        if (active(player).contains(NIGHT_VISION_CHARM)) {
            if (current == null) player.addEffect(new Potion(
                    PotionEffect.NIGHT_VISION, CHARM_AMPLIFIER, Potion.INFINITE_DURATION));
        } else if (charmed) {
            player.removeEffect(PotionEffect.NIGHT_VISION);
        }
    }

    /** Statistics that depend on where the player is, what time it is or which mob they are fighting. */
    public static ItemStatistics statistics(SkyBlockPlayer player, @Nullable LivingEntity enemy) {
        Set<ItemType> active = active(player);
        if (active.isEmpty()) return ItemStatistics.empty();

        ItemStatistics statistics = timeOfDay(active, SkyBlockCalendar.getHour());
        if (active.contains(WOOD_TALISMAN) && (isOn(ServerType.SKYBLOCK_THE_PARK) || isIn(player, WOOD_AFFINITY_REGIONS))) {
            statistics = statistics.addBase(ItemStatistic.SPEED, 10D);
        }
        if (player.isOnFire()) statistics = statistics.addBase(ItemStatistic.DEFENSE, burningDefense(active));
        if (active.contains(POCKET_ESPRESSO_MACHINE) && SoulflowAccessories.isRunning(player, POCKET_ESPRESSO_MACHINE)) {
            statistics = statistics.addBase(ItemStatistic.INTELLIGENCE, 100D);
        }
        if (active.contains(HANDY_BLOOD_CHALICE) && SoulflowAccessories.isRunning(player, HANDY_BLOOD_CHALICE)) {
            statistics = statistics.addBase(ItemStatistic.FEROCITY, 20D);
        }
        double bats = best(active, BAT_STATISTICS) * SummonedBats.count(player);
        if (bats > 0) {
            statistics = statistics.addBase(ItemStatistic.DEFENSE, bats).addBase(ItemStatistic.STRENGTH, bats)
                    .addBase(ItemStatistic.INTELLIGENCE, bats);
        }
        if (player.getInstance() != null && player.getInstance().getPlayers().size() >= CROWD_SIZE) {
            statistics = statistics.addBase(ItemStatistic.DAMAGE, best(active, CROWD_DAMAGE));
        }
        double intelligence = best(active, INTELLIGENCE_PERCENT);
        if (intelligence > 0) statistics = statistics.addMultiplicative(ItemStatistic.INTELLIGENCE, intelligence / 100);
        double masterMode = player.isInMasterMode() ? best(active, MASTER_MODE_PERCENT) : 0;
        if (masterMode > 0) {
            statistics = statistics.addMultiplicative(ItemStatistic.HEALTH, masterMode / 100)
                    .addMultiplicative(ItemStatistic.STRENGTH, masterMode / 100);
        }
        statistics = ItemStatistics.add(statistics, SeasonalAccessories.statistics(active));
        if (enemy instanceof SkyBlockMob mob) {
            statistics = statistics.addBase(ItemStatistic.MAGIC_FIND, magicFindAgainst(active, mob));
        }
        return statistics;
    }

    static ItemStatistics timeOfDay(Set<ItemType> active, int hour) {
        boolean day = hour >= 6 && hour < 20;
        double bonus = day ? best(active, new Line(10, SUNSHINE_CRYSTAL)) : best(active, new Line(5, NIGHT_CRYSTAL));
        return ItemStatistics.builder()
                .withBase(ItemStatistic.STRENGTH, bonus)
                .withBase(ItemStatistic.DEFENSE, bonus)
                .build();
    }

    static double magicFindAgainst(Set<ItemType> active, SkyBlockMob mob) {
        double magicFind = 0;
        if (mob.getMobTypes().contains(MobType.MAGMATIC)) magicFind += best(active, MAGMATIC_MAGIC_FIND);
        if (mob instanceof SeaCreatureMob creature && creature.isShark()) {
            magicFind += best(active, SHARK_MAGIC_FIND);
        }
        if (mob.getMobTypes().contains(MobType.ANIMAL)) magicFind += best(active, FROG_MAGIC_FIND);
        return magicFind;
    }

    /** The first Soul Campfire Badge gives 2 Defense while burning and every tier after it one more. */
    static double burningDefense(Set<ItemType> active) {
        return active.stream()
                .map(ItemType::name)
                .filter(name -> name.startsWith("SOUL_CAMPFIRE_TALISMAN_"))
                .mapToInt(name -> Integer.parseInt(name.substring("SOUL_CAMPFIRE_TALISMAN_".length())) + 1)
                .max().orElse(0);
    }

    static double best(Set<ItemType> active, Line... lines) {
        double best = 0;
        for (Line line : lines) {
            if (active.contains(line.accessory())) best = Math.max(best, line.value());
        }
        return best;
    }

    private static Set<ItemType> active(SkyBlockPlayer player) {
        return player.getStatistics().getActiveAccessories();
    }

    private static boolean isIn(SkyBlockPlayer player, Set<RegionType> regions) {
        return player.getRegion() != null && regions.contains(player.getRegion().getType());
    }

    private static boolean isOn(ServerType type) {
        return HypixelConst.getTypeLoader() != null && HypixelConst.getTypeLoader().getType() == type;
    }

    private record Line(double value, ItemType accessory) {
    }

    private record Protection(MobType type, Line... lines) {
    }
}
