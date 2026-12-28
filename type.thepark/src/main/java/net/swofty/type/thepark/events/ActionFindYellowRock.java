package net.swofty.type.thepark.events;

import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.romero.RomeroQuest;
import net.swofty.type.skyblockgeneric.romero.RomeroStep;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionFindYellowRock implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.CUSTOM, requireDataLoaded = true, phase = EventPhase.GAMEPLAY)
    public void run(CustomBlockBreakEvent event) {
        SkyBlockPlayer player = event.getPlayer();
        if (event.getMaterial() != Material.GOLD_ORE || RomeroQuest.step(player) != RomeroStep.SAVANNA_WOODLAND
                || RomeroQuest.phase(player) != RomeroQuest.Phase.FIND_ROMERO
                || player.getAmountInInventory(ItemType.YELLOW_ROCK) > 0) return;
        player.addAndUpdateItem(ItemType.YELLOW_ROCK);
    }
}
