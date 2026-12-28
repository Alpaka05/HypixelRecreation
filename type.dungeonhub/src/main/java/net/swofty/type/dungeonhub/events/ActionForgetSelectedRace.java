package net.swofty.type.dungeonhub.events;

import net.minestom.server.event.player.PlayerDisconnectEvent;
import net.swofty.type.dungeonhub.race.DungeonHubRaces;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.race.RaceManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionForgetSelectedRace implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(PlayerDisconnectEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        RaceManager selected = DungeonHubRaces.selected(player);
        if (selected != null) selected.cancelRace(player);
        DungeonHubRaces.forget(player.getUuid());
    }
}
