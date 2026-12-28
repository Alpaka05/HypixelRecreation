package net.swofty.type.skyblockgeneric.gui.inventories;

import java.util.ArrayList;
import java.util.List;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The New Year Cakes inside the bag in the player's hand. Clicking a cake moves it in or out. */
public class GUINewYearCakeBag extends HypixelInventoryGUI {
    private static final int CAPACITY = 54;

    private final int bagSlot;

    public GUINewYearCakeBag(int bagSlot) {
        super("New Year Cake Bag", InventoryType.CHEST_6_ROW);
        this.bagSlot = bagSlot;
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        List<Integer> years = years((SkyBlockPlayer) e.player());
        for (int slot = 0; slot < CAPACITY; slot++) {
            int index = slot;
            set(new GUIClickableItem(slot) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return index < years.size() ? new NonPlayerItemUpdater(cake(years.get(index))).getUpdatedItem()
                            : ItemStack.AIR.builder();
                }

                @Override
                public void run(InventoryPreClickEvent event, HypixelPlayer p) {
                    if (index < years.size()) takeOut((SkyBlockPlayer) p, years.get(index));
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
        SkyBlockItem item = new SkyBlockItem(clicked);
        if (item.getAttributeHandler().getPotentialType() != ItemType.NEW_YEAR_CAKE) return;

        int year = item.getAttributeHandler().getNewYearCakeYear();
        List<Integer> years = years(player);
        if (year < 0 || years.contains(year) || years.size() >= CAPACITY || !isBag(player)) return;
        player.getInventory().setItemStack(e.getSlot(), clicked.withAmount(clicked.amount() - 1));
        years.add(year);
        store(player, years);
    }

    private void takeOut(SkyBlockPlayer player, int year) {
        List<Integer> years = years(player);
        if (!isBag(player) || !years.remove((Integer) year)) return;
        store(player, years);
        player.addAndUpdateItem(cake(year));
    }

    private void store(SkyBlockPlayer player, List<Integer> years) {
        SkyBlockItem bag = new SkyBlockItem(player.getInventory().getItemStack(bagSlot));
        putCakes(bag, years);
        player.getInventory().setItemStack(bagSlot, bag.getItemStack());
        new GUINewYearCakeBag(bagSlot).open(player);
    }

    public static void putCakes(SkyBlockItem bag, List<Integer> years) {
        bag.getAttributeHandler().setCakeBag(years);
        bag.getAttributeHandler().setExtraDynamicStatistics(ItemStatistics.builder()
                .withBase(ItemStatistic.HEALTH, (double) years.stream().distinct().count()).build());
    }

    private boolean isBag(SkyBlockPlayer player) {
        return new SkyBlockItem(player.getInventory().getItemStack(bagSlot)).getAttributeHandler()
                .getPotentialType() == ItemType.NEW_YEAR_CAKE_BAG;
    }

    private List<Integer> years(SkyBlockPlayer player) {
        return isBag(player) ? new ArrayList<>(new SkyBlockItem(player.getInventory().getItemStack(bagSlot))
                .getAttributeHandler().getCakeBag()) : new ArrayList<>();
    }

    private static SkyBlockItem cake(int year) {
        SkyBlockItem cake = new SkyBlockItem(ItemType.NEW_YEAR_CAKE);
        cake.getAttributeHandler().setNewYearCakeYear(year);
        return cake;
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
