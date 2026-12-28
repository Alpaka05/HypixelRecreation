package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.List;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Saves the purse on death and takes the damage instead: whole, then cracked, then broken. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PiggyBank {
    private static final double MINIMUM_LOSS = 20_000;
    private static final double CRACKED_LOSS = 0.05;

    /** Wears the best Piggy Bank down and returns how many coins the death still costs. */
    public static double absorbDeath(SkyBlockPlayer player, double loss) {
        if (loss <= MINIMUM_LOSS) return loss;
        if (replace(player, ItemType.PIGGY_BANK, ItemType.CRACKED_PIGGY_BANK)) {
            player.sendMessage("<c>You died and your piggy bank cracked!");
            return 0;
        }
        if (replace(player, ItemType.CRACKED_PIGGY_BANK, ItemType.BROKEN_PIGGY_BANK)) {
            double lost = player.getCoins() * CRACKED_LOSS;
            player.sendMessage("<c>You died, lost {:,} coins and your piggy bank broke!", (long) lost);
            return lost;
        }
        return loss;
    }

    private static boolean replace(SkyBlockPlayer player, ItemType from, ItemType to) {
        List<ItemStack> stacks = List.of(player.getInventory().getItemStacks());
        for (int slot = 0; slot < stacks.size(); slot++) {
            SkyBlockItem item = new SkyBlockItem(stacks.get(slot));
            if (item.getAttributeHandler().getPotentialType() != from) continue;
            player.getInventory().setItemStack(slot,
                    PlayerItemUpdater.playerUpdate(player, worn(item, to).getItemStack()).build());
            return true;
        }

        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        for (var entry : bag.getAccessoryMap().entrySet()) {
            if (entry.getValue().getAttributeHandler().getPotentialType() != from) continue;
            entry.setValue(worn(entry.getValue(), to));
            return true;
        }
        return false;
    }

    private static SkyBlockItem worn(SkyBlockItem piggy, ItemType state) {
        SkyBlockItem worn = new SkyBlockItem(state);
        worn.copyModifiersFrom(piggy);
        return worn;
    }
}
