package net.swofty.type.skyblockgeneric.item.events;

import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.farming.RareCrops;

public final class RareCropEvents implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onHarvest(CustomBlockBreakEvent event) {
        if (event.getPlayerPlaced() || event.getDrops().isEmpty()) return;
        RareCrops.onHarvest(event.getPlayer(), event.getMaterial(), event.getPoint());
    }
}
