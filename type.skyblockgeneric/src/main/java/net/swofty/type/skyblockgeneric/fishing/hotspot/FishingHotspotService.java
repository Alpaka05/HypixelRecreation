package net.swofty.type.skyblockgeneric.fishing.hotspot;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.color.Color;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.entity.hologram.ServerHolograms;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.entity.FishingHook;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryPassives;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingHotspotService {
    public static final double RADIUS = 5.0D;
    private static final int OPEN_WATER_RADIUS = 2;
    private static final int PLACEMENT_ATTEMPTS = 10;
    private static final int RING_POINTS = 24;
    private static final double VISIBLE_DISTANCE = 48.0D;
    private static final Particle RING_PARTICLE = Particle.DUST.withProperties(new Color(255, 85, 255), 1.0F);

    private static final List<ActiveHotspot> ACTIVE = new CopyOnWriteArrayList<>();

    public static void start(Scheduler scheduler) {
        String serverType = HypixelConst.getTypeLoader().getType().name();
        List<HotspotDefinition> definitions = FishingRegistry.getHotspots().stream()
            .filter(definition -> serverType.equals(definition.serverType()))
            .toList();
        if (definitions.isEmpty()) {
            return;
        }

        scheduler.submitTask(() -> {
            tick(HypixelConst.getInstanceContainer(), definitions, System.currentTimeMillis());
            return TaskSchedule.tick(10);
        });
    }

    static void tick(Instance instance, List<HotspotDefinition> definitions, long now) {
        for (ActiveHotspot hotspot : ACTIVE) {
            if (now >= hotspot.expiresAt()) {
                expire(hotspot);
            } else {
                showRing(hotspot);
            }
        }

        if (instance == null || instance.getPlayers().isEmpty()) {
            return;
        }
        for (HotspotDefinition definition : definitions) {
            long active = ACTIVE.stream().filter(hotspot -> hotspot.definition() == definition).count();
            if (active < definition.maxActive()) {
                Pos position = findPosition(instance, definition);
                if (position != null) {
                    spawn(instance, definition, position, now);
                }
            }
        }
    }

    static @Nullable ActiveHotspot spawn(Instance instance, HotspotDefinition definition, Pos position, long now) {
        List<ItemStatistic> buffs = Arrays.stream(ItemStatistic.values())
            .filter(statistic -> definition.buffs().getOverall(statistic) != 0.0D)
            .toList();
        if (buffs.isEmpty()) {
            return null;
        }

        ItemStatistic statistic = buffs.get(ThreadLocalRandom.current().nextInt(buffs.size()));
        double amount = definition.buffs().getOverall(statistic);
        ServerHolograms.ExternalHologram hologram = ServerHolograms.ExternalHologram.builder()
            .instance(instance)
            .pos(position.add(0, 1.5, 0))
            .text(new String[]{
                "<d><l>HOTSPOT",
                "<color:" + statistic.getLoreColor() + ">+" + StringUtility.decimalify(amount, 1)
                    + statistic.getSuffix() + " " + statistic.getDisplayName()
            })
            .build();
        ServerHolograms.addExternalHologram(hologram);

        ActiveHotspot hotspot = new ActiveHotspot(definition, instance, position, statistic, amount,
            now + definition.durationSeconds() * 1000L, hologram);
        ACTIVE.add(hotspot);
        playersNear(hotspot).forEach(player -> player.playSound(
            Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 1.0F, 1.0F)));
        return hotspot;
    }

    /** Replaces the hotspot closest to expiring with one on open water around the player. */
    public static boolean spawnNear(SkyBlockPlayer player) {
        Instance instance = player.getInstance();
        String serverType = HypixelConst.getTypeLoader().getType().name();
        HotspotDefinition definition = FishingRegistry.getHotspots().stream()
            .filter(candidate -> serverType.equals(candidate.serverType()))
            .findFirst().orElse(null);
        if (instance == null || definition == null) {
            return false;
        }
        if (ACTIVE.stream().anyMatch(hotspot -> hotspot.instance() == instance
            && hotspot.position().distance(player.getPosition()) <= 24)) {
            return true;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS * 10; attempt++) {
            int x = player.getPosition().blockX() + random.nextInt(-16, 17);
            int z = player.getPosition().blockZ() + random.nextInt(-16, 17);
            Pos position = openWaterAt(instance, definition.medium(), x, z);
            if (position == null) {
                continue;
            }
            List<ActiveHotspot> active = ACTIVE.stream().filter(hotspot -> hotspot.definition() == definition).toList();
            if (active.size() >= definition.maxActive()) {
                expire(active.getFirst());
            }
            return spawn(instance, definition, position, System.currentTimeMillis()) != null;
        }
        return false;
    }

    public static @Nullable ActiveHotspot getHotspotAt(Instance instance, FishingMedium medium, Pos bobberPos) {
        for (ActiveHotspot hotspot : ACTIVE) {
            if (hotspot.definition().medium() == medium && hotspot.contains(instance, bobberPos)) {
                return hotspot;
            }
        }
        return null;
    }

    public static boolean isBobberInHotspot(SkyBlockPlayer player, FishingMedium medium, Pos bobberPos) {
        return getHotspotAt(player.getInstance(), medium, bobberPos) != null;
    }

    public static ItemStatistics getActiveHotspotBuffs(SkyBlockPlayer player, FishingMedium medium, Pos bobberPos) {
        ActiveHotspot hotspot = getHotspotAt(player.getInstance(), medium, bobberPos);
        if (hotspot == null) {
            return ItemStatistics.empty();
        }

        double multiplier = 1.0D;
        var sinker = FishingRodPartService.getSinker(new SkyBlockItem(player.getItemInMainHand()));
        if (sinker != null && sinker.getHotspotBuffMultiplier() > 0) {
            multiplier = sinker.getHotspotBuffMultiplier();
        }
        return ItemStatistics.add(
                ItemStatistics.builder().withBase(hotspot.statistic(), hotspot.amount() * multiplier).build(),
                AccessoryPassives.hotspotStatistics(player.getStatistics().getActiveAccessories()));
    }

    static @Nullable Pos findPosition(Instance instance, HotspotDefinition definition) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        if (!definition.spawnPoints().isEmpty()) {
            HotspotDefinition.SpawnPoint point = definition.spawnPoints().get(random.nextInt(definition.spawnPoints().size()));
            Pos position = new Pos(point.x(), point.y(), point.z());
            return isOccupied(instance, position) ? null : position;
        }

        List<Chunk> chunks = new ArrayList<>(instance.getChunks());
        if (chunks.isEmpty()) {
            return null;
        }
        for (int attempt = 0; attempt < PLACEMENT_ATTEMPTS; attempt++) {
            Chunk chunk = chunks.get(random.nextInt(chunks.size()));
            Pos position = openWaterAt(instance, definition.medium(),
                chunk.getChunkX() * Chunk.CHUNK_SIZE_X + random.nextInt(Chunk.CHUNK_SIZE_X),
                chunk.getChunkZ() * Chunk.CHUNK_SIZE_Z + random.nextInt(Chunk.CHUNK_SIZE_Z));
            if (position != null && isInRegion(definition, position) && !isOccupied(instance, position)) {
                return position;
            }
        }
        return null;
    }

    static @Nullable Pos openWaterAt(Instance instance, FishingMedium medium, int x, int z) {
        Chunk chunk = instance.getChunkAt(x, z);
        if (chunk == null) {
            return null;
        }

        int y = chunk.getMaxSection() * Chunk.CHUNK_SECTION_SIZE - 1;
        int minY = chunk.getMinSection() * Chunk.CHUNK_SECTION_SIZE;
        while (y >= minY && instance.getBlock(x, y, z).air()) {
            y--;
        }
        if (y < minY) {
            return null;
        }

        for (int dx = -OPEN_WATER_RADIUS; dx <= OPEN_WATER_RADIUS; dx++) {
            for (int dz = -OPEN_WATER_RADIUS; dz <= OPEN_WATER_RADIUS; dz++) {
                if (!instance.isChunkLoaded((x + dx) >> 4, (z + dz) >> 4)) {
                    return null;
                }
                Block above = instance.getBlock(x + dx, y + 1, z + dz);
                if (!medium.matches(instance.getBlock(x + dx, y, z + dz)) || !above.air()) {
                    return null;
                }
            }
        }
        return new Pos(x + 0.5, y + 1, z + 0.5);
    }

    static void clear() {
        ACTIVE.forEach(hotspot -> ServerHolograms.removeExternalHologram(hotspot.hologram()));
        ACTIVE.clear();
    }

    private static boolean isInRegion(HotspotDefinition definition, Pos position) {
        if (definition.regions().isEmpty()) {
            return true;
        }
        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(position);
        return region != null && definition.regions().contains(region.getType().name());
    }

    private static boolean isOccupied(Instance instance, Pos position) {
        return ACTIVE.stream().anyMatch(hotspot -> hotspot.instance() == instance
            && hotspot.position().distance(position) < RADIUS * 2);
    }

    private static void expire(ActiveHotspot hotspot) {
        ACTIVE.remove(hotspot);
        ServerHolograms.removeExternalHologram(hotspot.hologram());
        for (SkyBlockPlayer player : playersNear(hotspot)) {
            FishingHook hook = FishingHook.getFishingHookForOwner(player);
            if (hook != null && hook.getInstance() != null && hotspot.contains(hook.getInstance(), hook.getSpawnPosition())) {
                player.sendMessage("<d>The Fishing Hotspot faded away...");
            }
        }
    }

    private static void showRing(ActiveHotspot hotspot) {
        List<SkyBlockPlayer> players = playersNear(hotspot);
        if (players.isEmpty()) {
            return;
        }
        for (int point = 0; point < RING_POINTS; point++) {
            double angle = 2 * Math.PI * point / RING_POINTS;
            ParticlePacket packet = new ParticlePacket(RING_PARTICLE,
                hotspot.position().add(Math.cos(angle) * RADIUS, 0.1, Math.sin(angle) * RADIUS), Pos.ZERO, 0, 1);
            players.forEach(player -> player.sendPacket(packet));
        }
    }

    private static List<SkyBlockPlayer> playersNear(ActiveHotspot hotspot) {
        return SkyBlockGenericLoader.getLoadedPlayers().stream()
            .filter(player -> player.getInstance() == hotspot.instance())
            .filter(player -> player.getPosition().distance(hotspot.position()) <= VISIBLE_DISTANCE)
            .toList();
    }
}
