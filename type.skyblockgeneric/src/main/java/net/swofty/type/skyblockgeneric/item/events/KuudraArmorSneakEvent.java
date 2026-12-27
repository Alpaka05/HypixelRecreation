package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.event.player.PlayerInputEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public final class KuudraArmorSneakEvent implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerInputEvent event) {
        if (event.hasPressedShiftKey()) ArmorSetEffectDispatcher.onSneak((SkyBlockPlayer) event.getPlayer());
    }
}
