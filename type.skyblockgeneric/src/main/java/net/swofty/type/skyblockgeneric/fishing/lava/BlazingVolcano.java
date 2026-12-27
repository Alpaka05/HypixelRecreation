package net.swofty.type.skyblockgeneric.fishing.lava;

import lombok.experimental.UtilityClass;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class BlazingVolcano {
    private static final List<Pos> GEYSERS = List.of(
            new Pos(-396.5, 118, -771.5), new Pos(-389.5, 118, -753.5), new Pos(-385.5, 118, -794.5),
            new Pos(-376.5, 118, -766.5), new Pos(-364.5, 118, -760.5), new Pos(-359.5, 118, -781.5),
            new Pos(-356.5, 118, -796.5), new Pos(-343.5, 118, -785.5), new Pos(-348.5, 118, -765.5));
    private static final Duration GEYSER_DURATION = Duration.ofMinutes(10);
    private static final Duration ERUPTION_INTERVAL = Duration.ofHours(2);
    private static final int ERUPTION_INTERVAL_SPREAD_MINUTES = 15;
    private static final Duration GUSHER_START = Duration.ofMinutes(7);
    private static final Duration GUSHER_END = Duration.ofMinutes(16);
    private static final Duration SULPHUR_LIFETIME = Duration.ofMinutes(20);
    private static final double GEYSER_VIEW_DISTANCE = 96;

    private static volatile Pos geyser;
    private static volatile long eruptionEndsAt;

    public static void start(Instance instance) {
        var scheduler = MinecraftServer.getSchedulerManager();
        scheduler.buildTask(BlazingVolcano::moveGeyser).repeat(GEYSER_DURATION).schedule();
        scheduler.buildTask(() -> showGeyser(instance)).repeat(TaskSchedule.tick(10)).schedule();

        Duration interval = ERUPTION_INTERVAL.plusMinutes(ThreadLocalRandom.current().nextInt(ERUPTION_INTERVAL_SPREAD_MINUTES + 1));
        scheduler.buildTask(() -> eruptionEndsAt = System.currentTimeMillis() + rollEruptionDuration().toMillis())
                .delay(interval).repeat(interval).schedule();
        scheduler.buildTask(() -> {
            if (System.currentTimeMillis() < eruptionEndsAt) spewSulphurOre(instance);
        }).repeat(TaskSchedule.seconds(10)).schedule();
    }

    public static double geyserDistance(Point bobber) {
        Pos current = geyser;
        return current == null ? Double.MAX_VALUE : Math.hypot(bobber.x() - current.x(), bobber.z() - current.z());
    }

    public static boolean hasRecentlyErupted() {
        return isGusherWindow(eruptionEndsAt, System.currentTimeMillis());
    }

    static boolean isGusherWindow(long eruptionEndedAt, long now) {
        long passed = now - eruptionEndedAt;
        return eruptionEndedAt > 0 && passed >= GUSHER_START.toMillis() && passed <= GUSHER_END.toMillis();
    }

    static Duration rollEruptionDuration() {
        double[] chances = {27.12, 23.75, 20.34, 16.95, 6.78, 3.39, 1.69};
        double roll = ThreadLocalRandom.current().nextDouble(100);
        int minutes = 4;
        for (int i = 0; i < chances.length - 1 && (roll -= chances[i]) >= 0; i++) {
            minutes++;
        }
        return Duration.ofMinutes(minutes);
    }

    private static void moveGeyser() {
        geyser = GEYSERS.get(ThreadLocalRandom.current().nextInt(GEYSERS.size()));
    }

    private static void showGeyser(Instance instance) {
        Pos current = geyser;
        if (current == null) return;
        ParticlePacket packet = new ParticlePacket(Particle.CLOUD, current, new Pos(0.1, 0.6, 0.1), 0.05f, 15);
        instance.getPlayers().stream()
                .filter(player -> player.getPosition().distance(current) <= GEYSER_VIEW_DISTANCE)
                .forEach(player -> player.sendPacket(packet));
    }

    private static void spewSulphurOre(Instance instance) {
        SkyBlockRegion region = SkyBlockRegion.getRandomRegionOfType(RegionType.CRIMSON_ISLE);
        Pos landing = region == null ? null : region.getRandomPositionForEntity(instance);
        if (landing == null) return;
        instance.setBlock(landing, Block.SPONGE);
        MinecraftServer.getSchedulerManager().buildTask(() -> {
            if (instance.isChunkLoaded(landing) && instance.getBlock(landing).compare(Block.SPONGE)) {
                instance.setBlock(landing, Block.AIR);
            }
        }).delay(SULPHUR_LIFETIME).schedule();
    }
}
