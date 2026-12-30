package net.swofty.type.skyblockgeneric.foraging;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.skilltree.HotfService;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Shows players with the Precision Cutting perk the log to cut on the trees around them. */
public final class PrecisionCutting {
    private static final int RADIUS = 5;

    private PrecisionCutting() {
    }

    public static void start() {
        MinecraftServer.getSchedulerManager().buildTask(() -> SkyBlockGenericLoader.getLoadedPlayers().forEach(PrecisionCutting::show))
                .repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void show(SkyBlockPlayer player) {
        if (player.getInstance() == null || !HotmPerks.has(HotfService.activeTree(player), "precision_cutting")) return;
        for (Point log : ForagingTreeManager.markLogs(player, RADIUS)) {
            player.sendPacket(new ParticlePacket(Particle.HAPPY_VILLAGER, log.add(0.5, 0.5, 0.5), new Vec(0.5, 0.5, 0.5), 0, 12));
        }
    }
}
