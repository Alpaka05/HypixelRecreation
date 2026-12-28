package net.swofty.type.skyblockgeneric.gui.inventories.bazaar;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.RefreshingGUI;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector;
import net.swofty.type.skyblockgeneric.bazaar.BazaarProduct;
import net.swofty.type.skyblockgeneric.bazaar.BazaarRegistry;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.selections.GUIBazaarOrderAmountSelection;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.selections.GUIBazaarPriceSelection;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class GUIBazaarItem extends HypixelInventoryGUI implements RefreshingGUI {
    private final BazaarProduct product;
    private static final DecimalFormat FORMATTER = new DecimalFormat("#,###.##");
    private BazaarConnector.BazaarStatistics currentStats;

    public GUIBazaarItem(BazaarProduct product) {
        this(product, new GUIBazaar(BazaarRegistry.getCategory(product)));
    }

    public GUIBazaarItem(BazaarProduct product, HypixelInventoryGUI previous) {
        super(Text.key("gui_bazaar.item.title", BazaarRegistry.getSet(product).displayName(), product.displayName()), InventoryType.CHEST_4_ROW);
        this.product = product;

        fill(ItemStacks.named(Material.BLACK_STAINED_GLASS_PANE, ""));
        set(GUIClickableItem.getGoBackItem(30, previous));

        set(new GUIClickableItem(32) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                new GUIBazaarOrders().open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return ItemStacks.item(Material.BOOK, """
                        <key:gui_bazaar.item.manage_orders_button>
                        <key:gui_bazaar.item.manage_orders_button.lore.1>
                        <key:gui_bazaar.item.manage_orders_button.lore.2>""");
            }
        });

        set(new GUIClickableItem(31) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                new GUIBazaar(BazaarRegistry.getCategory(product)).open(p);
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return ItemStacks.head("c232e3820897429157619b0ee099fec0628f602fff12b695de54aef11d923ad7", """
                        <key:gui_bazaar.item.go_back_bazaar>
                        <key:gui_bazaar.item.go_back_bazaar.lore>""");
            }
        });

        set(new GUIItem(13) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return product.display();
            }
        });
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        SkyBlockPlayer player = (SkyBlockPlayer) e.player();
        if (player.isIronman()) {
            player.openView(new GUISpecialBazaar());
            return;
        }
        player.getBazaarConnector().getItemStatistics(product)
                .thenAccept(stats -> {
                    this.currentStats = stats;
                    updateItems(stats);
                });
    }

    private static void sendError(HypixelPlayer player, BazaarConnector.BazaarResult result) {
        player.sendMessage(Text.key("gui_bazaar.item.bazaar_result_prefix").append("<c> {}", result.message()));
    }

    private void updateItems(BazaarConnector.BazaarStatistics stats) {
        set(new GUIClickableItem(10) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                if (stats.bestAsk() <= 0) {
                    p.sendMessage(Text.key("gui_bazaar.item.buy_no_offers_message"));
                    return;
                }

                int maxSpace = product.maximumFitting(player);
                if (maxSpace <= 0) {
                    p.sendMessage(Text.key("gui_bazaar.item.buy_inventory_full"));
                    return;
                }

                double priceWithFee = stats.bestAsk() * 1.04;

                new GUIBazaarOrderAmountSelection(GUIBazaarItem.this, product, true, true, maxSpace, priceWithFee)
                        .openAmountSelection(player)
                        .thenAccept(amount -> {
                            if (amount <= 0) return;

                            player.getBazaarConnector().instantBuy(product, amount)
                                    .thenAccept(result -> {
                                        if (!result.success()) sendError(p, result);
                                        else p.closeInventory();
                                    });
                        });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.item.buy_instantly_subtitle"));
                lore.add(Text.literal(" "));

                if (stats.bestAsk() <= 0) {
                    lore.add(Text.key("gui_bazaar.item.buy_no_offers"));
                } else {
                    double priceWithFee = stats.bestAsk() * 1.04;
                    lore.add(Text.key("gui_bazaar.item.buy_price", FORMATTER.format(priceWithFee)));
                    lore.add(Text.key("gui_bazaar.item.buy_max_space", product.maximumFitting(player)));
                    lore.add(Text.literal(" "));
                    lore.add(Text.key("gui_bazaar.item.buy_click"));
                }

                return ItemStacks.item(Material.GOLDEN_HORSE_ARMOR, 1, Text.key("gui_bazaar.item.buy_instantly"), lore);
            }
        });

        set(new GUIClickableItem(11) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                int have = product.amountHeldBy(player);
                if (have <= 0) {
                    p.sendMessage(Text.key("gui_bazaar.item.sell_no_items", product.displayName()));
                    return;
                }

                if (stats.bestBid() <= 0) {
                    p.sendMessage(Text.key("gui_bazaar.item.sell_no_orders_message"));
                    return;
                }

                new GUIBazaarOrderAmountSelection(GUIBazaarItem.this, product, false, true, have, stats.bestBid())
                        .openAmountSelection(player)
                        .thenAccept(amount -> {
                            if (amount <= 0) return;

                            player.getBazaarConnector().instantSell(product, amount)
                                    .thenAccept(result -> {
                                        if (!result.success()) sendError(p, result);
                                        else p.closeInventory();
                                    });
                        });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.item.sell_instantly_subtitle"));
                lore.add(Text.literal(" "));

                int have = product.amountHeldBy(player);
                if (have <= 0) {
                    lore.add(Text.key("gui_bazaar.item.sell_have_zero"));
                } else if (stats.bestBid() <= 0) {
                    lore.add(Text.key("gui_bazaar.item.sell_have", have));
                    lore.add(Text.key("gui_bazaar.item.sell_no_orders"));
                } else {
                    lore.add(Text.key("gui_bazaar.item.sell_have", have));
                    lore.add(Text.key("gui_bazaar.item.sell_price", FORMATTER.format(stats.bestBid())));
                    lore.add(Text.literal(" "));
                    lore.add(Text.key("gui_bazaar.item.sell_click"));
                }

                return ItemStacks.item(Material.HOPPER, 1, Text.key("gui_bazaar.item.sell_instantly"), lore);
            }
        });

        set(new GUIClickableItem(15) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;

                new GUIBazaarOrderAmountSelection(GUIBazaarItem.this, product, true, false, product.maximumOrder(), stats.bestBid())
                        .openAmountSelection(player)
                        .thenAccept(amount -> {
                            if (amount <= 0) return;

                            new GUIBazaarPriceSelection(
                                    GUIBazaarItem.this, amount, stats.bestBid(), stats.bestAsk(), product, false
                            ).openPriceSelection(player).thenAccept(price -> {
                                if (price <= 0) return;

                                player.getBazaarConnector().createBuyOrder(product, price, amount)
                                        .thenAccept(result -> {
                                            if (result.success()) {
                                                p.sendMessage(Text.key("gui_bazaar.item.buy_order_created", amount, FORMATTER.format(price)));
                                                p.closeInventory();
                                            } else {
                                                sendError(p, result);
                                                GUIBazaarItem.this.open(p);
                                            }
                                        });
                            });
                        });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.item.create_buy_order_subtitle"));
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_bazaar.item.create_buy_order_max", product.maximumOrder()));
                if (stats.bestAsk() > 0) {
                    lore.add(Text.key("gui_bazaar.item.create_buy_order_best_ask", FORMATTER.format(stats.bestAsk())));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_bazaar.item.create_buy_order_click"));

                return ItemStacks.item(Material.FILLED_MAP, 1, Text.key("gui_bazaar.item.create_buy_order"), lore);
            }
        });

        set(new GUIClickableItem(16) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                int have = product.amountHeldBy(player);
                if (have <= 0) {
                    p.sendMessage(Text.key("gui_bazaar.item.sell_order_no_items", product.displayName()));
                    return;
                }

                new GUIBazaarOrderAmountSelection(GUIBazaarItem.this, product, false, false, have, stats.bestAsk())
                        .openAmountSelection(player)
                        .thenAccept(amount -> {
                            if (amount <= 0) return;

                            new GUIBazaarPriceSelection(
                                    GUIBazaarItem.this, amount, stats.bestBid(), stats.bestAsk(), product, true
                            ).openPriceSelection(player).thenAccept(price -> {
                                if (price <= 0) return;

                                player.getBazaarConnector().createSellOrder(product, price, amount)
                                        .thenAccept(result -> {
                                            if (result.success()) {
                                                p.sendMessage(Text.key("gui_bazaar.item.sell_order_created", amount, FORMATTER.format(price)));
                                                p.closeInventory();
                                            } else {
                                                sendError(p, result);
                                                GUIBazaarItem.this.open(p);
                                            }
                                        });
                            });
                        });
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                List<Text> lore = new ArrayList<>();
                lore.add(Text.key("gui_bazaar.item.create_sell_order_subtitle"));
                lore.add(Text.literal(" "));
                int have = product.amountHeldBy(player);
                lore.add(Text.key("gui_bazaar.item.create_sell_order_have", have));
                if (stats.bestBid() > 0) {
                    lore.add(Text.key("gui_bazaar.item.create_sell_order_best_bid", FORMATTER.format(stats.bestBid())));
                }
                lore.add(Text.literal(" "));
                lore.add(Text.key("gui_bazaar.item.create_sell_order_click"));

                return ItemStacks.item(Material.MAP, 1, Text.key("gui_bazaar.item.create_sell_order"), lore);
            }
        });

        updateItemStacks(getInventory(), getPlayer());
    }

    @Override
    public void refreshItems(HypixelPlayer p) {
        SkyBlockPlayer player = (SkyBlockPlayer) p;
        if (currentStats != null) {
            player.getBazaarConnector().getItemStatistics(product)
                    .thenAccept(stats -> {
                        this.currentStats = stats;
                        updateItems(stats);
                    });
        }
    }

    @Override
    public int refreshRate() {
        return 40;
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
