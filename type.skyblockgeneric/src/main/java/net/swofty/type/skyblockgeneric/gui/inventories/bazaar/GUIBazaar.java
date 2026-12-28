package net.swofty.type.skyblockgeneric.gui.inventories.bazaar;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.Prices;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIQueryItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.bazaar.BazaarCategories;
import net.swofty.type.skyblockgeneric.bazaar.BazaarItemSet;
import net.swofty.type.skyblockgeneric.bazaar.BazaarProduct;
import net.swofty.type.skyblockgeneric.bazaar.BazaarRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GUIBazaar extends HypixelInventoryGUI implements RefreshingGUI {
    private static final int[] SLOTS = {
            11, 12, 13, 14, 15, 16,
            20, 21, 22, 23, 24, 25,
            29, 30, 31, 32, 33, 34,
            38, 39, 40, 41, 42, 43
    };
    private static final int LISTED_PRODUCTS = 12;

    private final BazaarCategories category;
    private Map<String, Prices> prices = Map.of();

    public GUIBazaar(BazaarCategories category) {
        super(Text.key("gui_bazaar.main.title", StringUtility.toNormalCase(category.name())), InventoryType.CHEST_6_ROW);
        this.category = category;

        fill(ItemStacks.named(category.getGlassItem(), ""));
        set(GUIClickableItem.getCloseItem(49));

        set(new GUIQueryItem(45) {
            @Override
            public HypixelInventoryGUI onQueryFinish(String query, HypixelPlayer player) {
                if (query == null || query.isBlank()) return GUIBazaar.this;
                return new GUIBazaarItemSet(category, new BazaarItemSet(query.trim(), BazaarRegistry.search(query), List.of()),
                        GUIBazaar.this);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer player) {
                return ItemStacks.item(Material.OAK_SIGN, """
                        <key:gui_bazaar.main.search>
                        <key:gui_bazaar.main.search.lore.1>

                        <key:gui_bazaar.main.search.lore.2>""");
            }
        });
        set(new GUIClickableItem(47) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarSellAll(GUIBazaar.this, false).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.CHEST, """
                        <key:gui_bazaar.main.sell_inventory>
                        <key:gui_bazaar.main.sell_inventory.lore.1>
                        <key:gui_bazaar.main.sell_inventory.lore.2>
                        <key:gui_bazaar.main.sell_inventory.lore.3>

                        <key:gui_bazaar.main.sell_all_click>""");
            }
        });
        set(new GUIClickableItem(48) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarSellAll(GUIBazaar.this, true).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.CAULDRON, """
                        <key:gui_bazaar.main.sell_sacks>
                        <key:gui_bazaar.main.sell_sacks.lore.1>
                        <key:gui_bazaar.main.sell_sacks.lore.2>

                        <key:gui_bazaar.main.sell_all_click>""");
            }
        });
        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarOrders().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.BOOK, """
                        <key:gui_bazaar.main.manage_orders_button>
                        <key:gui_bazaar.main.manage_orders_button.lore.1>
                        <key:gui_bazaar.main.manage_orders_button.lore.2>""");
            }
        });

        for (BazaarCategories tab : BazaarCategories.values()) {
            set(new GUIClickableItem(tab.ordinal() * 9) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    new GUIBazaar(tab).open(p);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    ItemStack.Builder builder = ItemStacks.item(tab.getDisplayItem(), 1,
                            Text.parse(tab.getColor() + StringUtility.toNormalCase(tab.name())),
                            List.of(
                                    Text.key("gui_bazaar.main.category_subtitle"),
                                    Text.literal(" "),
                                    Text.key(category == tab ? "gui_bazaar.main.category_viewing" : "gui_bazaar.main.category_click")
                            ));
                    return category == tab ? ItemStacks.enchanted(builder) : builder;
                }
            });
        }

        List<BazaarItemSet> sets = category.getItems();
        for (int i = 0; i < SLOTS.length; i++) {
            if (i >= sets.size()) {
                set(SLOTS[i], ItemStack.builder(Material.AIR));
                continue;
            }
            set(setItem(SLOTS[i], sets.get(i)));
        }
    }

    private GUIClickableItem setItem(int slot, BazaarItemSet set) {
        List<BazaarProduct> products = set.allProducts().toList();
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                if (products.size() == 1) new GUIBazaarItem(products.getFirst()).open(p);
                else new GUIBazaarItemSet(category, set, GUIBazaar.this).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.main.item_set_products", products.size()));
                lore.add(Text.literal(" "));
                for (BazaarProduct product : products.subList(0, Math.min(products.size(), LISTED_PRODUCTS))) {
                    Prices price = prices.getOrDefault(product.id(), new Prices(0, 0));
                    lore.add(Text.of("<color:{}>▶ <7>{} <c>{:short} <8>| <a>{:short}", product.rarity().getColor(),
                            product.displayName(), price.bestAsk(), price.bestBid()));
                }
                if (products.size() > LISTED_PRODUCTS) {
                    lore.add(Text.key("gui_bazaar.main.item_set_more", products.size() - LISTED_PRODUCTS));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_bazaar.main.item_set_click"));
                return ItemStacks.lore(ItemStacks.customName(set.icon().display(),
                        Text.parse(category.getColor() + set.displayName())), lore);
            }
        };
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        if (player.isIronman()) {
            player.openView(new GUISpecialBazaar());
            return;
        }
        refreshItems(player);
    }

    @Override
    public void refreshItems(HypixelPlayer p) {
        SkyBlockPlayer player = (SkyBlockPlayer) p;
        player.getBazaarConnector().getPrices().whenComplete((current, error) -> {
            if (error != null) {
                player.sendMessage(Text.key("gui_bazaar.main.offline_message"));
                player.closeInventory();
                return;
            }
            prices = current;
            updateItemStacks(getInventory(), player);
        });
    }

    @Override
    public int refreshRate() {
        return 100;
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
