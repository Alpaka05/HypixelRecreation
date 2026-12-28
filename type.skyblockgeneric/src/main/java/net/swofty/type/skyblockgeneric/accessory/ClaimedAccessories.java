package net.swofty.type.skyblockgeneric.accessory;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.data.datapoints.DatapointStringList;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.gui.inventories.ClaimRewardView;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

/** Accessories a player is handed exactly once per profile. */
public final class ClaimedAccessories {
    private ClaimedAccessories() {
    }

    public static boolean has(SkyBlockPlayer player, ItemType accessory) {
        return datapoint(player).getValue().contains(accessory.name());
    }

    public static void mark(SkyBlockPlayer player, ItemType accessory) {
        if (has(player, accessory)) return;
        List<String> claimed = new ArrayList<>(datapoint(player).getValue());
        claimed.add(accessory.name());
        datapoint(player).setValue(claimed);
    }

    public static void offer(SkyBlockPlayer player, ItemType accessory) {
        player.openView(new ClaimRewardView(), new ClaimRewardView.State(new SkyBlockItem(accessory),
                () -> !has(player, accessory), () -> mark(player, accessory)));
    }

    private static DatapointStringList datapoint(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.CLAIMED_ACCESSORIES, DatapointStringList.class);
    }
}
