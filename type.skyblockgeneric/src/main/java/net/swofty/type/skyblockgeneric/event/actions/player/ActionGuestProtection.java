package net.swofty.type.skyblockgeneric.event.actions.player;

import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.trait.CancellableEvent;
import net.minestom.server.event.trait.PlayerEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.block.blocks.BlockCenturyCake;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Guests may look at an island but not touch it. Runs before every other handler of these events. */
public class ActionGuestProtection implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, phase = EventPhase.GAMEPLAY, order = -100)
    public void onBreak(PlayerBlockBreakEvent event) {
        cancelForGuests(event);
    }

    @PhasedEvent(node = EventNodes.PLAYER, phase = EventPhase.GAMEPLAY, order = -100)
    public void onPlace(PlayerBlockPlaceEvent event) {
        cancelForGuests(event);
    }

    @PhasedEvent(node = EventNodes.PLAYER, phase = EventPhase.GAMEPLAY, order = -100)
    public void onInteract(PlayerBlockInteractEvent event) {
        if (!BlockCenturyCake.isCake(event.getBlock())) cancelForGuests(event);
    }

    private static <E extends PlayerEvent & CancellableEvent> void cancelForGuests(E event) {
        if (((SkyBlockPlayer) event.getPlayer()).isGuest()) event.setCancelled(true);
    }
}
