package net.swofty.type.skyblockgeneric.event.actions.item;

import net.minestom.server.event.player.PlayerHandAnimationEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.enchantment.impl.EnchantmentRend;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionRendLeftClick implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerHandAnimationEvent event) {
        EnchantmentRend.rip((SkyBlockPlayer) event.getPlayer());
    }
}
