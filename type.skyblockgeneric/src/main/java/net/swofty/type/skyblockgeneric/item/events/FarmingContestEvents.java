package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.minestom.server.event.player.PlayerSpawnEvent;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public final class FarmingContestEvents implements HypixelEventClass {
    private static final TaskSchedule SETTLE_DELAY = TaskSchedule.seconds(5);

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onHarvest(CustomBlockBreakEvent event) {
        if (!event.getPlayerPlaced()) JacobContests.onHarvest(event.getPlayer(), event.getDrops());
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onSpawn(PlayerSpawnEvent event) {
        if (!event.isFirstSpawn()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        player.scheduler().buildTask(() -> JacobContests.settle(player)).delay(SETTLE_DELAY).schedule();
    }

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.DISCONNECT)
    public void onQuit(PlayerDisconnectEvent event) {
        JacobContests.submitRunning((SkyBlockPlayer) event.getPlayer());
    }
}
