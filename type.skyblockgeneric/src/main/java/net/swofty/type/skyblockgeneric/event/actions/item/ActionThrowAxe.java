package net.swofty.type.skyblockgeneric.event.actions.item;

import net.minestom.server.entity.Player;
import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerUseItemEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.foraging.AxeThrow;
import net.swofty.type.skyblockgeneric.foraging.ForagingTreeManager;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionThrowAxe implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerUseItemEvent event) {
        if (event.getHand() == PlayerHand.MAIN) use(event.getPlayer());
    }

    /** The client strips a log in reach on its own and then never sends that the item was used. */
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerBlockInteractEvent event) {
        if (event.getHand() == PlayerHand.MAIN && ForagingTreeManager.isTreeLog(event.getBlock())) use(event.getPlayer());
    }

    private static void use(Player player) {
        AxeThrow.use((SkyBlockPlayer) player, new SkyBlockItem(player.getItemInMainHand()));
    }
}
