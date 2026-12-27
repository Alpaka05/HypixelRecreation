package net.swofty.type.skyblockgeneric.event.actions.custom.bestiary;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.mob.BestiaryMob;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;

public class ActionBestiaryMobKill implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerKilledSkyBlockMobEvent event) {
        if (event.getKilledMob() instanceof BestiaryMob mob) {
            event.getPlayer().getBestiaryData().increase(mob, 1);
        }
    }
}
