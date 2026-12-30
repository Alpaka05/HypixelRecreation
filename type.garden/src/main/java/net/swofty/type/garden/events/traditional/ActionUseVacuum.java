package net.swofty.type.garden.events.traditional;

import net.minestom.server.event.player.PlayerUseItemEvent;
import net.swofty.type.garden.greenhouse.WateringCan;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.pest.GardenPestHunt;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionUseVacuum implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerUseItemEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        SkyBlockItem item = new SkyBlockItem(event.getItemStack());
        SkyBlockGarden garden = GardenGuiSupport.garden(player);
        if (garden != null && player.isOnGarden() && WateringCan.use(player, garden, item)) return;
        if (player.isOnGarden() && GardenPestHunt.isVacuum(item.getAttributeHandler().getPotentialType())) {
            GardenPestHunt.vacuum(player, item);
        }
    }
}
