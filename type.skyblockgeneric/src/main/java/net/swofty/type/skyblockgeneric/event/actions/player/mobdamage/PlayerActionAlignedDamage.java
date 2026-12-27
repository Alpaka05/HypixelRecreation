package net.swofty.type.skyblockgeneric.event.actions.player.mobdamage;

import net.minestom.server.event.entity.EntityDamageEvent;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.slayer.enderman.CellsAlignment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class PlayerActionAlignedDamage implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.ENTITY, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(EntityDamageEvent event) {
        if (event.getEntity() instanceof SkyBlockPlayer player) {
            CellsAlignment.split(player, event.getDamage());
        }
    }
}
