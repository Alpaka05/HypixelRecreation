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
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.bazaar.BazaarCategories;
import net.swofty.type.skyblockgeneric.bazaar.BazaarItemSet;
import net.swofty.type.skyblockgeneric.bazaar.BazaarProduct;
import net.swofty.type.skyblockgeneric.bazaar.BazaarRegistry;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GUIBazaarItemSet extends HypixelInventoryGUI implements RefreshingGUI {
    private static final Map<Integer, int[]> SLOTS = Map.of(
            0, new int[]{},
            1, new int[]{13},
            2, new int[]{12, 14},
            3, new int[]{11, 13, 15},
            4, new int[]{10, 12, 14, 16},
            5, new int[]{11, 12, 13, 14, 15},
            6, new int[]{11, 12, 13, 14, 15, 22},
            7, new int[]{10, 11, 12, 13, 14, 15, 16},
            8, new int[]{11, 12, 13, 14, 15, 21, 22, 23},
            9, new int[]{10, 11, 12, 13, 14, 15, 16, 21, 23}
    );
    private static final int[] PAGE_SLOTS = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
    };

    private final BazaarCategories category;
    private final BazaarItemSet itemSet;
    private final HypixelInventoryGUI previous;
    private final int page;
    private Map<String, Prices> prices = Map.of();

    public GUIBazaarItemSet(BazaarCategories category, BazaarItemSet itemSet, HypixelInventoryGUI previous) {
        this(category, itemSet, previous, 0);
    }

    private GUIBazaarItemSet(BazaarCategories category, BazaarItemSet itemSet, HypixelInventoryGUI previous, int page) {
        super(Text.key("gui_bazaar.item_set.title", StringUtility.toNormalCase(category.name()), itemSet.displayName()),
                isPaged(itemSet) ? InventoryType.CHEST_6_ROW : InventoryType.CHEST_4_ROW);
        this.category = category;
        this.itemSet = itemSet;
        this.previous = previous;
        this.page = page;

        fill(ItemStacks.named(Material.BLACK_STAINED_GLASS_PANE, ""));
        int bottomRow = size.getSize() - 9;
        set(GUIClickableItem.getGoBackItem(bottomRow + 3, previous));
        set(GUIClickableItem.getCloseItem(bottomRow + 4));
        set(new GUIClickableItem(bottomRow + 5) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarOrders().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.BOOK, """
                        <key:gui_bazaar.item_set.manage_orders_button>
                        <key:gui_bazaar.item_set.manage_orders_button.lore.1>
                        <key:gui_bazaar.item_set.manage_orders_button.lore.2>
                        <key:gui_bazaar.item_set.manage_orders_button.lore.3>""");
            }
        });

        List<GUIClickableItem> entries = new ArrayList<>();
        int total = itemSet.products().size() + itemSet.groups().size();
        int[] slots = isPaged(itemSet) ? PAGE_SLOTS : SLOTS.get(total);
        int first = page * PAGE_SLOTS.length;
        for (int i = first; i < Math.min(total, first + slots.length); i++) {
            int slot = slots[i - first];
            entries.add(i < itemSet.products().size() ? productItem(slot, itemSet.products().get(i))
                    : groupItem(slot, itemSet.groups().get(i - itemSet.products().size())));
        }
        entries.forEach(this::set);

        if (page > 0) set(pageItem(bottomRow, page - 1, "<key:gui_bazaar.item_set.previous_page>"));
        if (first + slots.length < total) set(pageItem(bottomRow + 8, page + 1, "<key:gui_bazaar.item_set.next_page>"));
    }

    private static boolean isPaged(BazaarItemSet set) {
        return !SLOTS.containsKey(set.products().size() + set.groups().size());
    }

    private GUIClickableItem pageItem(int slot, int target, String name) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarItemSet(category, itemSet, previous, target).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.ARROW, name);
            }
        };
    }

    private GUIClickableItem groupItem(int slot, BazaarItemSet group) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarItemSet(category, group, GUIBazaarItemSet.this).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.lore(ItemStacks.customName(group.icon().display(),
                        Text.parse(category.getColor() + group.displayName())), List.of(
                        Text.key("gui_bazaar.main.item_set_products", group.allProducts().count()),
                        Text.literal(" "),
                        Text.key("gui_bazaar.main.item_set_click")));
            }
        };
    }

    private GUIClickableItem productItem(int slot, BazaarProduct product) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                new GUIBazaarItem(product, GUIBazaarItemSet.this).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                Prices price = prices.getOrDefault(product.id(), new Prices(0, 0));
                DecimalFormat format = new DecimalFormat("#,###.#");
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.item_set.commodity_label", StringUtility.toNormalCase(product.rarity().name())));
                lore.add(Text.literal(" "));
                if (price.bestAsk() > 0) {
                    lore.add(Text.key("gui_bazaar.item_set.buy_price", format.format(price.bestAsk())));
                } else {
                    lore.add(Text.key("gui_bazaar.item_set.buy_price_none"));
                    lore.add(Text.key("gui_bazaar.item_set.buy_price_none_desc"));
                }
                lore.add(Text.literal(" "));
                if (price.bestBid() > 0) {
                    lore.add(Text.key("gui_bazaar.item_set.sell_price", format.format(price.bestBid())));
                } else {
                    lore.add(Text.key("gui_bazaar.item_set.sell_price_none"));
                    lore.add(Text.key("gui_bazaar.item_set.sell_price_none_desc"));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_bazaar.item_set.click_to_view"));
                return ItemStacks.lore(ItemStacks.customName(product.display(), product.coloredName()), lore);
            }
        };
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        refreshItems(e.player());
    }

    @Override
    public boolean allowHotkeying() {
        return false;
    }

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
        BazaarProduct product = BazaarRegistry.getProduct(new SkyBlockItem(e.getClickedItem()));
        if (product == null) return;
        new GUIBazaarItem(product, this).open((SkyBlockPlayer) e.getPlayer());
    }

    @Override
    public void refreshItems(HypixelPlayer p) {
        SkyBlockPlayer player = (SkyBlockPlayer) p;
        player.getBazaarConnector().getPrices().whenComplete((current, error) -> {
            if (error != null) {
                player.sendMessage(Text.key("gui_bazaar.item_set.offline_message"));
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
}
