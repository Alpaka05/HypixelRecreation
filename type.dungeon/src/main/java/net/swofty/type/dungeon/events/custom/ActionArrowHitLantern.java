package net.swofty.type.dungeon.events.custom;

import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.ArrowHitBlockEvent;

public class ActionArrowHitLantern implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(ArrowHitBlockEvent event) {
        if (!(event.getShooter() instanceof DungeonPlayer player)) return;
        CatacombsGame game = player.getGame();
        if (game != null) game.onArrowHit(player, event.getHitPosition());
    }
}
