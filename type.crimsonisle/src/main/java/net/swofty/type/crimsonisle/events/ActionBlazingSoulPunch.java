package net.swofty.type.crimsonisle.events;

import net.minestom.server.event.entity.EntityAttackEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss.BlazingSoul;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionBlazingSoulPunch implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(EntityAttackEvent event) {
        if (event.getEntity() instanceof SkyBlockPlayer player && event.getTarget() instanceof BlazingSoul soul) {
            soul.launch(player);
        }
    }
}
