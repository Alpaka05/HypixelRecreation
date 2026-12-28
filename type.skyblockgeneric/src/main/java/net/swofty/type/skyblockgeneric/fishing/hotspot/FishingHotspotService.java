package net.swofty.type.skyblockgeneric.fishing.hotspot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.entity.hologram.HologramEntity;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.entity.FishingHook;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingHotspotService {
    private static final int RING_PARTICLES = 32;
    private static final double LABEL_HEIGHT = 2;

    private static final Map<ActiveHotspot, HologramEntity> LABELS = new HashMap<>();
    private static volatile List<ActiveHotspot> active = List.of();

    public static void start() {
        String serverType = HypixelConst.getTypeLoader().getType().name();
        List<HotspotDefinition> definitions = FishingRegistry.getHotspots().stream()
            .filter(definition -> definition.spawnPoints().stream().anyMatch(point -> isOnServer(point, serverType)))
            .toList();
        if (definitions.isEmpty()) return;

        MinecraftServer.getSchedulerManager().buildTask(() -> tick(definitions, serverType))
            .repeat(TaskSchedule.seconds(1)).schedule();
    }

    public static List<ActiveHotspot> getActiveHotspots() {
        return active;
    }

    public static boolean isBobberInHotspot(SkyBlockPlayer player, FishingMedium medium, Pos bobberPos) {
        return active.stream().anyMatch(hotspot -> hotspot.definition().medium() == medium && hotspot.contains(bobberPos));
    }

    public static ItemStatistics getActiveHotspotBuffs(SkyBlockPlayer player, FishingMedium medium, Pos bobberPos) {
        List<ActiveHotspot> matching = active.stream()
            .filter(hotspot -> hotspot.definition().medium() == medium && hotspot.contains(bobberPos))
            .toList();
        if (matching.isEmpty()) return ItemStatistics.empty();

        var sinker = FishingRodPartService.getSinker(new SkyBlockItem(player.getItemInMainHand()));
        double multiplier = sinker != null && sinker.getHotspotBuffMultiplier() > 0 ? sinker.getHotspotBuffMultiplier() : 1;
        ItemStatistics.Builder builder = ItemStatistics.builder();
        for (ActiveHotspot hotspot : matching) {
            builder.withBase(hotspot.buff(), hotspot.amount() * multiplier);
        }
        return builder.build();
    }

    /** Drops expired hotspots and fills up each definition, moving to a spot that was not just used when there is one. */
    static List<ActiveHotspot> rotate(List<ActiveHotspot> current, List<HotspotDefinition> definitions, String serverType,
                                      long now, RandomGenerator random) {
        List<ActiveHotspot> next = new ArrayList<>(current.stream().filter(hotspot -> hotspot.expiresAt() > now).toList());
        for (HotspotDefinition definition : definitions) {
            List<ItemStatistic> buffs = possibleBuffs(definition);
            if (buffs.isEmpty()) continue;

            List<HotspotDefinition.SpawnPoint> free = new ArrayList<>(definition.spawnPoints().stream()
                .filter(point -> isOnServer(point, serverType))
                .filter(point -> next.stream().noneMatch(hotspot -> hotspot.point().equals(point)))
                .toList());
            long running = next.stream().filter(hotspot -> hotspot.definition().id().equals(definition.id())).count();
            for (; running < definition.maxActive() && !free.isEmpty(); running++) {
                List<HotspotDefinition.SpawnPoint> fresh = free.stream()
                    .filter(point -> current.stream().noneMatch(hotspot -> hotspot.point().equals(point)))
                    .toList();
                List<HotspotDefinition.SpawnPoint> choices = fresh.isEmpty() ? free : fresh;
                HotspotDefinition.SpawnPoint point = choices.get(random.nextInt(choices.size()));
                ItemStatistic buff = buffs.get(random.nextInt(buffs.size()));
                free.remove(point);
                next.add(new ActiveHotspot(definition, point, buff, definition.buffs().getOverall(buff),
                    now + definition.durationSeconds() * 1000L));
            }
        }
        return List.copyOf(next);
    }

    private static List<ItemStatistic> possibleBuffs(HotspotDefinition definition) {
        List<ItemStatistic> buffs = new ArrayList<>();
        for (ItemStatistic statistic : ItemStatistic.values()) {
            if (definition.buffs().getOverall(statistic) == 0) continue;
            if (statistic == ItemStatistic.TROPHY_FISH_CHANCE && definition.medium() != FishingMedium.LAVA) continue;
            buffs.add(statistic);
        }
        return buffs;
    }

    private static boolean isOnServer(HotspotDefinition.SpawnPoint point, String serverType) {
        return point.serverType() == null || point.serverType().equals(serverType);
    }

    private static void tick(List<HotspotDefinition> definitions, String serverType) {
        Instance instance = HypixelConst.getInstanceContainer();
        if (instance == null) return;

        List<ActiveHotspot> previous = active;
        List<ActiveHotspot> current = rotate(previous, definitions, serverType, System.currentTimeMillis(), RandomGenerator.getDefault());
        active = current;

        for (ActiveHotspot hotspot : previous) {
            if (!current.contains(hotspot)) fade(hotspot);
        }
        for (ActiveHotspot hotspot : current) {
            LABELS.computeIfAbsent(hotspot, added -> spawnLabel(added, instance));
            showRing(hotspot, instance);
        }
    }

    private static HologramEntity spawnLabel(ActiveHotspot hotspot, Instance instance) {
        HologramEntity label = new HologramEntity(Text.of("<color:{0}>+{1} {2}", hotspot.buff().getDisplayColor(),
            StringUtility.decimalify(hotspot.amount(), 1), Text.component(hotspot.buff().getCompleteDisplayName())));
        label.setInstance(instance, center(hotspot).add(0, LABEL_HEIGHT, 0));
        return label;
    }

    private static void fade(ActiveHotspot hotspot) {
        HologramEntity label = LABELS.remove(hotspot);
        if (label != null) label.remove();

        for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) {
            FishingHook hook = FishingHook.getFishingHookForOwner(player);
            if (hook != null && hotspot.contains(hook.getSpawnPosition())) {
                player.sendMessage("<d>The Fishing Hotspot faded away...");
            }
        }
    }

    private static void showRing(ActiveHotspot hotspot, Instance instance) {
        Particle particle = hotspot.definition().medium() == FishingMedium.LAVA ? Particle.FLAME : Particle.BUBBLE_POP;
        for (int i = 0; i < RING_PARTICLES; i++) {
            double angle = Math.PI * 2 * i / RING_PARTICLES;
            instance.sendGroupedPacket(new ParticlePacket(particle,
                center(hotspot).add(Math.cos(angle) * ActiveHotspot.RADIUS, 0.1, Math.sin(angle) * ActiveHotspot.RADIUS),
                Pos.ZERO, 0, 1));
        }
    }

    private static Pos center(ActiveHotspot hotspot) {
        return new Pos(hotspot.point().x(), hotspot.point().y(), hotspot.point().z());
    }
}
