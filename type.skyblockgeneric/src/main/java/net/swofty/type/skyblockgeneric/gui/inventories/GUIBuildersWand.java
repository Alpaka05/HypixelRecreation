package net.swofty.type.skyblockgeneric.gui.inventories;

import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.building.BuildersWand;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** The storage inside the Builder's Wand in the player's hand. Clicking a stack moves it in or out. */
public class GUIBuildersWand extends HypixelInventoryGUI {
    private static final int CAPACITY = 54;

    private final int wandSlot;

    public GUIBuildersWand(int wandSlot) {
        super("Builder's Wand", InventoryType.CHEST_6_ROW);
        this.wandSlot = wandSlot;
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        List<SkyBlockItem> storage = BuildersWand.storage(wand((SkyBlockPlayer) e.player()));
        for (int slot = 0; slot < CAPACITY; slot++) {
            int index = slot;
            set(new GUIClickableItem(slot) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return index < storage.size() ? new NonPlayerItemUpdater(storage.get(index)).getUpdatedItem()
                            : ItemStack.AIR.builder();
                }

                @Override
                public void run(InventoryPreClickEvent event, HypixelPlayer p) {
                    takeOut((SkyBlockPlayer) p, index);
                }
            });
        }
        updateItemStacks(getInventory(), getPlayer());
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
        SkyBlockPlayer player = (SkyBlockPlayer) e.getPlayer();
        ItemStack clicked = player.getInventory().getItemStack(e.getSlot());
        if (!SkyBlockItem.isSkyBlockItem(clicked)) return;
        SkyBlockItem wand = wand(player);
        SkyBlockItem item = new SkyBlockItem(clicked);
        List<SkyBlockItem> storage = BuildersWand.storage(wand);
        if (!isWand(wand) || storage.size() >= CAPACITY || !BuildersWand.canStore(item)) return;

        player.getInventory().setItemStack(e.getSlot(), ItemStack.AIR);
        storage.add(item);
        store(player, wand, storage);
    }

    private void takeOut(SkyBlockPlayer player, int index) {
        SkyBlockItem wand = wand(player);
        List<SkyBlockItem> storage = BuildersWand.storage(wand);
        if (!isWand(wand) || index >= storage.size()) return;
        SkyBlockItem taken = storage.remove(index);
        store(player, wand, storage);
        player.addAndUpdateItem(taken);
    }

    private void store(SkyBlockPlayer player, SkyBlockItem wand, List<SkyBlockItem> storage) {
        BuildersWand.store(wand, storage);
        player.getInventory().setItemStack(wandSlot, wand.getItemStack());
        new GUIBuildersWand(wandSlot).open(player);
    }

    private SkyBlockItem wand(SkyBlockPlayer player) {
        return new SkyBlockItem(player.getInventory().getItemStack(wandSlot));
    }

    private static boolean isWand(SkyBlockItem item) {
        return item.getItemType() == ItemType.BUILDERS_WAND && item.getAmount() == 1;
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onClose(InventoryCloseEvent e, CloseReason reason) {
    }

    @Override
    public void suddenlyQuit(Inventory inventory, HypixelPlayer player) {
    }
}
