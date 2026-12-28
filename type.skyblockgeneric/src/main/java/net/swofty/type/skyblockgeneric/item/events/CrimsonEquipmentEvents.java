package net.swofty.type.skyblockgeneric.item.events;

import net.minestom.server.item.Material;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.event.custom.PlayerKilledSkyBlockMobEvent;
import net.swofty.type.skyblockgeneric.item.handlers.equipment.CrimsonEquipment;

public final class CrimsonEquipmentEvents implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onKill(PlayerKilledSkyBlockMobEvent event) {
        CrimsonEquipment.onMobKill(event.getPlayer(), event.getKilledMob());
    }

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void onMine(CustomBlockBreakEvent event) {
        if (event.getMaterial() == Material.GLOWSTONE && !event.getPlayerPlaced()) {
            CrimsonEquipment.onGlowstoneMined(event.getPlayer());
        }
    }
}
