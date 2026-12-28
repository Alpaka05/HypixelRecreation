package net.swofty.type.jerrysworkshop.events;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.jerrysworkshop.treasure.FrozenTreasures;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;

public class ActionCollectFrozenTreasure implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(CustomBlockBreakEvent event) {
        FrozenTreasures.collect(event.getPlayer(), event.getPoint());
    }
}
