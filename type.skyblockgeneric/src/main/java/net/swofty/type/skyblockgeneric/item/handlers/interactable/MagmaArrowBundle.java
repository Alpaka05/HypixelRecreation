package net.swofty.type.skyblockgeneric.item.handlers.interactable;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointQuiver;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags.GUIQuiver;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.stream.IntStream;

@UtilityClass
public class MagmaArrowBundle {
    private static final int STACKS = 4;
    private static final int STACK_SIZE = 64;
    private static final int REQUIRED_COMBAT_LEVEL = 25;

    public static void open(SkyBlockPlayer player) {
        if (player.getSkills().getCurrentLevel(SkillCategories.COMBAT) < REQUIRED_COMBAT_LEVEL) {
            player.sendMessage("<c>You need Combat Skill {} to use this!", REQUIRED_COMBAT_LEVEL);
            return;
        }

        DatapointQuiver.PlayerQuiver quiver = player.getQuiver();
        List<Integer> freeSlots = IntStream.range(0, GUIQuiver.getUnlockedSlots(player))
                .filter(slot -> quiver.getInSlot(slot) == null || quiver.getInSlot(slot).isNA() || quiver.getInSlot(slot).isAir())
                .boxed().toList();
        if (freeSlots.size() < STACKS) {
            player.sendMessage("<c>Your quiver doesn't have enough space!");
            return;
        }

        player.setItemInMainHand(player.getItemInMainHand().consume(1));
        freeSlots.stream().limit(STACKS).forEach(slot ->
                quiver.getQuiverMap().put(slot, new SkyBlockItem(ItemType.MAGMA_ARROW, STACK_SIZE)));
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.QUIVER, DatapointQuiver.class).setValue(quiver);
        player.playSuccessSound();
    }
}
