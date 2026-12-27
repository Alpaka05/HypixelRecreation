package net.swofty.type.crimsonisle.events;

import net.minestom.server.event.player.PlayerMoveEvent;
import net.swofty.type.crimsonisle.npcs.NPCElle;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionExploreCrimsonIsle;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionGuardFactionLeaders implements HypixelEventClass {
    private static final int CHIEFS_HUT_UPPER_FLOOR = 108;

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerMoveEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (!player.getMissionData().isCurrentlyActive(MissionExploreCrimsonIsle.ID)) return;

        SkyBlockRegion region = SkyBlockRegion.getRegionOfPosition(event.getNewPosition());
        if (region == null) return;

        boolean chiefsHut = region.getType() == RegionType.CHIEFS_HUT
                && event.getNewPosition().y() >= CHIEFS_HUT_UPPER_FLOOR;
        if (chiefsHut || region.getType() == RegionType.THRONE_ROOM) {
            NPCElle.stopAtFactionLeader(player, chiefsHut);
        }
    }
}
