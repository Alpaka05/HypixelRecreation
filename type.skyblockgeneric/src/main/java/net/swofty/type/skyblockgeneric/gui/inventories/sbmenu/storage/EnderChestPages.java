package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.storage;

import lombok.experimental.UtilityClass;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointStorage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.TreeSet;

@UtilityClass
class EnderChestPages {

    /**
     * The unlocked pages, and those from before the upgrade existed for as long as they still hold items.
     */
    static NavigableSet<Integer> accessible(SkyBlockPlayer player) {
        DatapointStorage.PlayerStorage storage = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.STORAGE, DatapointStorage.class).getValue();
        int unlocked = 1 + CommunityUpgrades.getLevel(player, CommunityUpgrade.ENDER_CHEST_PAGES);
        for (int page = 1; page <= unlocked; page++) storage.addPage(page);

        NavigableSet<Integer> pages = new TreeSet<>();
        for (DatapointStorage.PlayerStorage.StorageSlot slot : storage.slots) {
            if (slot.getPage() <= unlocked || holdsItems(slot)) pages.add(slot.getPage());
        }
        return pages;
    }

    private static boolean holdsItems(DatapointStorage.PlayerStorage.StorageSlot slot) {
        return Arrays.stream(slot.getItems()).anyMatch(item -> item != null && !item.isNA() && !item.isAir());
    }
}
