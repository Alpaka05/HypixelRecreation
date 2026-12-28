package net.swofty.type.crimsonisle.events;

import net.minestom.server.entity.Player;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.swofty.type.crimsonisle.matriarch.Matriarch;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;

public class ActionStomachHit implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(EntityAttackEvent event) {
        if (event.getEntity() instanceof Player player) Matriarch.hit(player, event.getTarget());
    }
}
