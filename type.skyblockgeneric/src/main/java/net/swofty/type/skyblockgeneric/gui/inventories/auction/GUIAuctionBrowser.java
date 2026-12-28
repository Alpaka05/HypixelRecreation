package net.swofty.type.skyblockgeneric.gui.inventories.auction;

import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.generic.gui.inventory.item.GUIQueryItem;
import net.swofty.commons.skyblock.item.Rarity;
import lombok.Getter;
import lombok.Setter;
import net.minestom.server.event.inventory.InventoryCloseEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.ServiceType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.protocol.objects.auctions.AuctionFetchItemsProtocol;
import net.swofty.commons.skyblock.auctions.AuctionCategories;
import net.swofty.commons.skyblock.auctions.AuctionItem;
import net.swofty.commons.skyblock.auctions.AuctionsFilter;
import net.swofty.commons.skyblock.auctions.AuctionsSorting;
import net.swofty.commons.text.Text;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.generic.utility.PaginationList;
import org.tinylog.Logger;
import net.swofty.type.skyblockgeneric.auction.AuctionItemLoreHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Setter
public class GUIAuctionBrowser extends HypixelInventoryGUI implements RefreshingGUI {
    private static final int[] PAGINATED_SLOTS = new int[]{
            11, 12, 13, 14, 15, 16,
            20, 21, 22, 23, 24, 25,
            29, 30, 31, 32, 33, 34,
            38, 39, 40, 41, 42, 43
    };

    private AuctionsSorting sorting = AuctionsSorting.HIGHEST_BID;
    private AuctionsFilter filter = AuctionsFilter.SHOW_ALL;
    @Getter
    private AuctionCategories category = AuctionCategories.WEAPONS;

    private int page = 1;
    private String search = "";
    private Rarity tier;
    private List<AuctionItem> itemCache = List.of();

    public GUIAuctionBrowser() {
        super(Text.key("gui_auction.browser.title"), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        setItems();
        Thread.startVirtualThread(this::updateItemsCache);
    }

    private void updateItemsCache() {
        AuctionFetchItemsProtocol.AuctionFetchItemsMessage message =
                new AuctionFetchItemsProtocol.AuctionFetchItemsMessage(
                        sorting,
                        filter,
                        category
                );

        new ProxyService(ServiceType.AUCTION_HOUSE).handleRequest(message)
                .thenAccept(responseRaw -> {
                    AuctionFetchItemsProtocol.AuctionFetchItemsResponse response = (AuctionFetchItemsProtocol.AuctionFetchItemsResponse) responseRaw;
                    itemCache = response.items();
                    setItems();
                    updateItemStacks(getInventory(), getPlayer());
                })
                .exceptionally(ex -> {
                    Logger.error(ex, "Auction browse failed for category {}", category);
                    return null;
                });
    }

    private List<AuctionItem> getMatchingItems() {
        String query = search.toLowerCase();
        return itemCache.stream().filter(auction -> {
            SkyBlockItem item = new SkyBlockItem(auction.getItem());
            if (tier != null && item.getAttributeHandler().getRarity() != tier) return false;
            return query.isEmpty() || item.getDisplayName().toLowerCase().contains(query)
                    || item.getLoreText().stream().anyMatch(line -> line.plain().toLowerCase().contains(query));
        }).toList();
    }

    private void setItems() {
        fill(ItemStacks.named(category.getMaterial(), ""));
        set(GUIClickableItem.getGoBackItem(49, new GUIAuctionHouse()));
        setTitle(Text.key("gui_auction.browser.title_with_category",
            StringUtility.toNormalCase(category.name())));

        set(new GUIClickableItem(50) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                AuctionsSorting nextSort = sorting.next();
                setSorting(nextSort);

                if (filter.equals(AuctionsFilter.BIN_ONLY)) {
                    // Ensure that the auctions sorting isn't MOST_BIDS
                    if (nextSort.equals(AuctionsSorting.MOST_BIDS)) {
                        setSorting(AuctionsSorting.HIGHEST_BID);
                    }
                }

                Thread.startVirtualThread(() -> updateItemsCache());
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>(List.of(Text.literal(" ")));

                Arrays.stream(AuctionsSorting.values()).forEach(sort -> {
                    if (filter.equals(AuctionsFilter.BIN_ONLY)) {
                        if (sort.equals(AuctionsSorting.MOST_BIDS)) {
                            return;
                        }
                    }

                    if (sort == sorting) {
                        lore.add(Text.of("<key:'gui_auction.browser.sort_selected_prefix'><b>{}",
                                StringUtility.toNormalCase(sort.name())));
                    } else {
                        lore.add(Text.of("<key:'gui_auction.browser.sort_unselected_prefix'><7>{}",
                                StringUtility.toNormalCase(sort.name())));
                    }
                });

                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.browser.sort_click"));

                return ItemStacks.item(Material.HOPPER, 1,
                        Text.key("gui_auction.browser.sort_button"), lore);
            }
        });
        set(new GUIClickableItem(52) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                if (e.getClick() instanceof Click.Right) {
                    AuctionsFilter nextFilter = filter.previous();
                    setFilter(nextFilter);

                    Thread.startVirtualThread(() -> updateItemsCache());
                    return;
                }
                AuctionsFilter nextFilter = filter.next();
                setFilter(nextFilter);

                Thread.startVirtualThread(() -> updateItemsCache());
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>(List.of(Text.literal(" ")));

                Arrays.stream(AuctionsFilter.values()).forEach(filter -> {
                    if (filter == GUIAuctionBrowser.this.filter) {
                        lore.add(Text.of("<key:'gui_auction.browser.filter_selected_prefix'><b>{}",
                                StringUtility.toNormalCase(filter.name())));
                    } else {
                        lore.add(Text.of("<key:'gui_auction.browser.filter_unselected_prefix'><7>{}",
                                StringUtility.toNormalCase(filter.name())));
                    }
                });

                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.browser.filter_right_click"));
                lore.add(Text.key("gui_auction.browser.filter_click"));

                return ItemStacks.item(Material.GOLD_BLOCK, 1,
                        Text.key("gui_auction.browser.filter_button"), lore);
            }
        });
        for (int i = 0; i < AuctionCategories.values().length; i++) {
            AuctionCategories category = AuctionCategories.values()[i];
            set(new GUIClickableItem(i * 9) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    if (category.equals(getCategory())) {
                        return;
                    }

                    setCategory(category);
                    page = 1;
                    Thread.startVirtualThread(() -> updateItemsCache());
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    List<Text> lore = new ArrayList<>(List.of(
                            Text.key("gui_auction.browser.category_subtitle"),
                            Text.literal(" "),
                            Text.key("gui_auction.browser.category_examples")));
                    category.getExamples().forEach(example ->
                            lore.add(Text.of("<key:'gui_auction.browser.category_example_prefix'><7>{}", example)));
                    lore.add(Text.literal(" "));

                    if (category.equals(getCategory())) {
                        lore.add(Text.key("gui_auction.browser.category_browsing"));
                    } else {
                        lore.add(Text.key("gui_auction.browser.category_click"));
                    }

                    return ItemStacks.item(category.getDisplayMaterial(), 1,
                            Text.of("<color:{}>{}", category.getColor(), StringUtility.toNormalCase(category.name())), lore);
                }
            });
        }

        PaginationList<AuctionItem> pages = new PaginationList<>(getMatchingItems(), PAGINATED_SLOTS.length);
        int pageCount = Math.max(1, pages.getPageCount());
        page = Math.clamp(page, 1, pageCount);
        List<AuctionItem> visible = pages.isEmpty() ? List.of() : pages.getPage(page);
        for (int i = 0; i < PAGINATED_SLOTS.length; i++) {
            if (i >= visible.size()) {
                set(PAGINATED_SLOTS[i], ItemStack.builder(Material.AIR));
                continue;
            }
            AuctionItem auctionItem = visible.get(i);
            set(new GUIClickableItem(PAGINATED_SLOTS[i]) {
                @Override
                public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                    new GUIAuctionViewItem(auctionItem.getUuid(), GUIAuctionBrowser.this).open(p);
                }

                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    return ItemStacks.lore(
                            PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(auctionItem.getItem()).getItemStack()),
                            new AuctionItemLoreHandler(auctionItem).getLoreTexts(player));
                }
            });
        }

        if (page > 1) set(pageButton(46, page - 1, pageCount, "gui_auction.browser.previous_page"));
        if (page < pageCount) set(pageButton(53, page + 1, pageCount, "gui_auction.browser.next_page"));
        set(new GUIQueryItem(48) {
            @Override
            public HypixelInventoryGUI onQueryFinish(String query, HypixelPlayer player) {
                search = query == null ? "" : query.trim();
                page = 1;
                return GUIAuctionBrowser.this;
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>(Text.keyLines("gui_auction.browser.search.lore"));
                if (!search.isEmpty()) lore.add(Text.key("gui_auction.browser.search_filter", search));
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.browser.search_click"));
                return ItemStacks.item(Material.OAK_SIGN, 1, Text.key("gui_auction.browser.search"), lore);
            }
        });
        set(new GUIClickableItem(51) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                int next = (tier == null ? 0 : tier.ordinal() + 1) % (Rarity.VERY_SPECIAL.ordinal() + 2);
                tier = next > Rarity.VERY_SPECIAL.ordinal() ? null : Rarity.values()[next];
                page = 1;
                setItems();
                updateItemStacks(getInventory(), p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                List<Text> lore = new ArrayList<>(List.of(Text.literal(" ")));
                lore.add(tier == null ? Text.of("<8>▶ No filter") : Text.of("<7>No filter"));
                for (Rarity rarity : Rarity.values()) {
                    if (rarity == Rarity.ADMIN) continue;
                    String name = StringUtility.toNormalCase(rarity.name());
                    lore.add(rarity == tier ? Text.of("<color:{}>▶ {}", rarity.getColor(), name) : Text.of("<7>{}", name));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_auction.browser.tier_click"));
                return ItemStacks.item(Material.ENDER_EYE, 1, Text.key("gui_auction.browser.tier"), lore);
            }
        });
    }

    private GUIClickableItem pageButton(int slot, int target, int pageCount, String nameKey) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                page = target;
                setItems();
                updateItemStacks(getInventory(), p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.ARROW, 1, Text.key(nameKey), List.of(
                        Text.of("<7>({}/{})", target, pageCount),
                        Text.literal(" "),
                        Text.key("gui_auction.browser.page_click")));
            }
        };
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

    @Override
    public void onBottomClick(InventoryPreClickEvent e) {
        e.setCancelled(true);
    }

    @Override
    public void refreshItems(HypixelPlayer player) {
        new ProxyService(ServiceType.AUCTION_HOUSE).isOnline().thenAccept(online -> {
            if (!online) {
                player.sendMessage(Text.key("gui_auction.browser.offline_message"));
                player.closeInventory();
                return;
            }
            updateItemsCache();
        });
    }

    @Override
    public int refreshRate() {
        return 40;
    }
}
