package net.swofty.type.garden.events.traditional;

import net.minestom.server.entity.PlayerHand;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.swofty.type.garden.farming.GardenFarming;
import net.swofty.type.garden.greenhouse.GreenhouseRuntime;
import net.swofty.type.garden.gui.GardenGuiSupport;
import net.swofty.type.garden.user.SkyBlockGarden;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionGardenInteract implements HypixelEventClass {
    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(PlayerBlockInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        SkyBlockGarden garden = GardenGuiSupport.garden(player);
        if (event.getHand() != PlayerHand.MAIN || garden == null || !player.isOnGarden()) return;
        if (GreenhouseRuntime.use(player, garden, event.getBlockPosition())
                || GardenFarming.use(player, garden, event.getBlockPosition(), event.getBlock(), event.getBlockFace())) {
            event.setBlockingItemUse(true);
        }
    }
}
