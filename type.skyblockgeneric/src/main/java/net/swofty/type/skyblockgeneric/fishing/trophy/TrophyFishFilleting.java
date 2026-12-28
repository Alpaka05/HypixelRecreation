package net.swofty.type.skyblockgeneric.fishing.trophy;

import lombok.experimental.UtilityClass;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@UtilityClass
public class TrophyFishFilleting {
    private static final int INVENTORY_SIZE = 36;
    private static final int STACK_SIZE = 64;

    public static int filletInventory(SkyBlockPlayer player) {
        int magmafish = 0;
        for (int slot = 0; slot < INVENTORY_SIZE; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir()) continue;
            int value = value(new SkyBlockItem(stack).getAttributeHandler().getPotentialType());
            if (value == 0) continue;
            magmafish += value * stack.amount();
            player.getInventory().setItemStack(slot, ItemStack.AIR);
        }
        for (int left = magmafish; left > 0; left -= STACK_SIZE) {
            player.addAndUpdateItem(new SkyBlockItem(ItemType.MAGMAFISH, Math.min(left, STACK_SIZE)));
        }
        return magmafish;
    }

    public static int value(ItemType item) {
        if (item == null) return 0;
        for (TrophyFishDefinition fish : FishingRegistry.getTrophyFish()) {
            for (TrophyTier tier : TrophyTier.values()) {
                if (fish.itemType(tier) == item) return fish.filletValue(tier);
            }
        }
        return 0;
    }
}
