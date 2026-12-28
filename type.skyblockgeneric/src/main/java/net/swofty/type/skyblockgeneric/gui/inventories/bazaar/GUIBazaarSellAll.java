package net.swofty.type.skyblockgeneric.gui.inventories.bazaar;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.Prices;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector;
import net.swofty.type.skyblockgeneric.bazaar.BazaarProduct;
import net.swofty.type.skyblockgeneric.bazaar.BazaarRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class GUIBazaarSellAll extends HypixelInventoryGUI {
    private static final int LISTED_PRODUCTS = 20;

    private final boolean fromSacks;

    public GUIBazaarSellAll(HypixelInventoryGUI previous, boolean fromSacks) {
        super(Text.key("gui_bazaar.sell_all.title"), InventoryType.CHEST_4_ROW);
        this.fromSacks = fromSacks;
        fill(ItemStacks.named(Material.BLACK_STAINED_GLASS_PANE, ""));
        set(GUIClickableItem.getGoBackItem(31, previous));
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        player.getBazaarConnector().getPrices().whenComplete((prices, error) -> {
            if (error != null) {
                player.sendMessage(Text.key("gui_bazaar.main.offline_message"));
                player.closeInventory();
                return;
            }
            Map<BazaarProduct, Integer> amounts = fromSacks ? sackContents(player) : inventoryContents(player);
            amounts.keySet().removeIf(product -> prices.getOrDefault(product.id(), new Prices(0, 0)).bestBid() <= 0);
            showOffer(player, amounts, prices);
        });
    }

    private static Map<BazaarProduct, Integer> inventoryContents(SkyBlockPlayer player) {
        Map<BazaarProduct, Integer> amounts = new LinkedHashMap<>();
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir()) continue;
            BazaarProduct product = BazaarRegistry.getProduct(new SkyBlockItem(stack));
            if (product != null) amounts.merge(product, stack.amount(), Integer::sum);
        }
        return amounts;
    }

    private static Map<BazaarProduct, Integer> sackContents(SkyBlockPlayer player) {
        Map<BazaarProduct, Integer> amounts = new LinkedHashMap<>();
        player.getSackItems().getItems().forEach((type, amount) -> {
            BazaarProduct product = BazaarRegistry.getProduct(type.name());
            if (product != null && amount > 0) amounts.put(product, amount);
        });
        return amounts;
    }

    private void showOffer(SkyBlockPlayer player, Map<BazaarProduct, Integer> amounts, Map<String, Prices> prices) {
        List<Text> lore = new ArrayList<>();
        double total = 0;
        for (var entry : amounts.entrySet()) {
            double value = entry.getValue() * prices.get(entry.getKey().id()).bestBid()
                    * (1 - player.getBazaarConnector().getTaxRate());
            total += value;
            if (lore.size() < LISTED_PRODUCTS) {
                lore.add(Text.of("<a>{:,}<7>x {} <7>for <6>{:,} coins", entry.getValue(),
                        entry.getKey().coloredName(), Math.round(value)));
            }
        }
        lore.add(Text.literal(" "));
        if (amounts.isEmpty()) {
            lore.add(Text.key("gui_bazaar.sell_all.nothing"));
        } else {
            lore.add(Text.of("<7>You earn: <6>{:,} coins", Math.round(total)));
            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.main.sell_all_click"));
        }

        AtomicBoolean sold = new AtomicBoolean();
        set(new GUIClickableItem(13) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                if (amounts.isEmpty() || !sold.compareAndSet(false, true)) return;
                BazaarConnector connector = player.getBazaarConnector();
                amounts.forEach((product, amount) -> {
                    if (fromSacks) connector.instantSellFromSacks(product, amount);
                    else connector.instantSell(product, amount);
                });
                player.closeInventory();
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(fromSacks ? Material.CAULDRON : Material.CHEST, 1, Text.key(fromSacks
                        ? "gui_bazaar.main.sell_sacks" : "gui_bazaar.main.sell_inventory"), lore);
            }
        });
        updateItemStacks(getInventory(), player);
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
    }
}
