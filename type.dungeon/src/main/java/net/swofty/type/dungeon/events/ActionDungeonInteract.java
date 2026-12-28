package net.swofty.type.dungeon.events;

import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;

public class ActionDungeonInteract implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerBlockInteractEvent event) {
        if (event.getHand() != PlayerHand.MAIN) return;
        DungeonPlayer player = (DungeonPlayer) event.getPlayer();
        CatacombsGame game = player.getGame();
        if (game != null && game.onBlockClick(player, event.getBlockPosition())) event.setBlockingItemUse(true);
    }
}
