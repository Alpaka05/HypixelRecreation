package net.swofty.type.skyblockgeneric.gui.inventories.bazaar;

import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.inventory.item.GUIClickableItem;
import net.swofty.type.generic.gui.inventory.item.GUIItem;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector;
import net.swofty.type.skyblockgeneric.bazaar.BazaarProduct;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.CompletedBazaarTransaction;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class GUIBazaarOrders extends HypixelInventoryGUI {
    private static final int[] SELL_SLOTS = {10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25};
    private static final int[] BUY_SLOTS = {28, 29, 30, 31, 32, 33, 34, 37, 38, 39, 40, 41, 42, 43};
    private static final DecimalFormat FORMATTER = new DecimalFormat("#,###.##");

    public GUIBazaarOrders() {
        super(Text.key("gui_bazaar.orders.title"), InventoryType.CHEST_6_ROW);
        fill(ItemStacks.named(Material.GRAY_STAINED_GLASS_PANE, ""));

        set(new GUIItem(4) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.GOLD_INGOT, 1, Text.key("gui_bazaar.orders.sell_orders_header"),
                        Text.keyLines("gui_bazaar.orders.sell_orders_header.lore"));
            }
        });

        set(new GUIItem(49) {
            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                return ItemStacks.item(Material.EMERALD, 1, Text.key("gui_bazaar.orders.buy_orders_header"),
                        Text.keyLines("gui_bazaar.orders.buy_orders_header.lore"));
            }
        });
    }

    @Override
    public void onOpen(InventoryGUIOpenEvent e) {
        ((SkyBlockPlayer) e.player()).getBazaarConnector().getPendingOrders()
                .thenAccept(orders -> loadAndDisplayOrders(((SkyBlockPlayer) e.player()), orders));
    }

    private void loadAndDisplayOrders(SkyBlockPlayer player, List<BazaarConnector.BazaarOrder> activeOrders) {
        var completedTransactions = player.getSkyblockDataHandler().get(
                SkyBlockDataHandler.Data.COMPLETED_BAZAAR_TRANSACTIONS,
                DatapointCompletedBazaarTransactions.class
        ).getValue();

        var unclaimedTransactions = completedTransactions.getUnclaimedTransactions();

        Map<UUID, List<DatapointCompletedBazaarTransactions.CompletedBazaarTransaction>> groupedCompletions =
                unclaimedTransactions.stream()
                        .filter(tx -> tx.getRelatedOrderId() != null)
                        .collect(Collectors.groupingBy(DatapointCompletedBazaarTransactions.CompletedBazaarTransaction::getRelatedOrderId));

        List<OrderDisplayItem> displayItems = new ArrayList<>();

        for (var activeOrder : activeOrders) {
            var completions = groupedCompletions.get(activeOrder.orderId());
            if (completions != null && !completions.isEmpty()) {
                displayItems.add(new OrderDisplayItem(activeOrder, completions, true));
            } else {
                displayItems.add(new OrderDisplayItem(activeOrder, null, false));
            }
        }

        for (var entry : groupedCompletions.entrySet()) {
            UUID orderId = entry.getKey();
            var completions = entry.getValue();

            boolean hasActiveOrder = activeOrders.stream()
                    .anyMatch(order -> order.orderId().equals(orderId));

            if (!hasActiveOrder) {
                displayItems.add(new OrderDisplayItem(null, completions, true));
            }
        }

        updateOrderDisplay(displayItems);
    }

    private void updateOrderDisplay(List<OrderDisplayItem> items) {
        clearSlots();

        int sellIndex = 0, buyIndex = 0;

        for (OrderDisplayItem item : items) {
            boolean isSell = item.isSellOrder();
            int[] slots = isSell ? SELL_SLOTS : BUY_SLOTS;
            int index = isSell ? sellIndex++ : buyIndex++;

            if (index >= slots.length) continue;

            int slot = slots[index];
            set(createOrderItem(slot, item));
        }

        if (sellIndex == 0) {
            set(new GUIItem(SELL_SLOTS[0]) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    return ItemStacks.item(Material.BARRIER, 1, Text.key("gui_bazaar.orders.no_sell_orders"),
                            Text.keyLines("gui_bazaar.orders.no_sell_orders.lore"));
                }
            });
        }

        if (buyIndex == 0) {
            set(new GUIItem(BUY_SLOTS[0]) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    SkyBlockPlayer player = (SkyBlockPlayer) p;
                    return ItemStacks.item(Material.BARRIER, 1, Text.key("gui_bazaar.orders.no_buy_orders"),
                            Text.keyLines("gui_bazaar.orders.no_buy_orders.lore"));
                }
            });
        }

        updateItemStacks(getInventory(), getPlayer());
    }

    private GUIClickableItem createOrderItem(int slot, OrderDisplayItem item) {
        return new GUIClickableItem(slot) {
            @Override
            public void run(InventoryPreClickEvent e, HypixelPlayer p) {
                if (item.isCompleted()) {
                    new GUIBazaarOrderCompletedOptions(item.getCompletions(), item.getActiveOrder()).open(p);
                } else {
                    new GUIBazaarOrderOptions(item.getActiveOrder()).open(p);
                }
            }

            @Override
            public ItemStack.Builder getItem(HypixelPlayer p) {
                SkyBlockPlayer player = (SkyBlockPlayer) p;
                return item.createDisplayItem();
            }
        };
    }

    private void clearSlots() {
        for (int slot : SELL_SLOTS) {
            set(new GUIItem(slot) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStack.builder(Material.AIR);
                }
            });
        }
        for (int slot : BUY_SLOTS) {
            set(new GUIItem(slot) {
                @Override
                public ItemStack.Builder getItem(HypixelPlayer p) {
                    return ItemStack.builder(Material.AIR);
                }
            });
        }
    }

    private static class OrderDisplayItem {
        private final BazaarConnector.BazaarOrder activeOrder;
        private final List<DatapointCompletedBazaarTransactions.CompletedBazaarTransaction> completions;
        private final boolean isCompleted;

        public OrderDisplayItem(BazaarConnector.BazaarOrder activeOrder,
                                List<DatapointCompletedBazaarTransactions.CompletedBazaarTransaction> completions,
                                boolean isCompleted) {
            this.activeOrder = activeOrder;
            this.completions = completions;
            this.isCompleted = isCompleted;
        }

        public boolean isSellOrder() {
            if (activeOrder != null) {
                return activeOrder.side() == BazaarConnector.OrderSide.SELL;
            } else if (completions != null && !completions.isEmpty()) {
                var firstCompletion = completions.getFirst();
                return firstCompletion.getType() == DatapointCompletedBazaarTransactions.TransactionType.SELL_COMPLETED ||
                        firstCompletion.getType() == DatapointCompletedBazaarTransactions.TransactionType.SELL_ORDER_EXPIRED;
            }
            return false;
        }

        public boolean isCompleted() {
            return isCompleted;
        }

        public BazaarConnector.BazaarOrder getActiveOrder() {
            return activeOrder;
        }

        public List<DatapointCompletedBazaarTransactions.CompletedBazaarTransaction> getCompletions() {
            return completions;
        }

        public ItemStack.Builder createDisplayItem() {
            if (isCompleted && completions != null && !completions.isEmpty()) {
                return createCompletedOrderDisplay();
            } else if (activeOrder != null) {
                return createActiveOrderDisplay();
            }
            return ItemStack.builder(Material.AIR);
        }

        private static ItemStack.Builder icon(@Nullable BazaarProduct product, Text name, List<Text> lore) {
            ItemStack.Builder builder = product == null ? ItemStack.builder(Material.BARRIER) : product.display();
            return ItemStacks.lore(ItemStacks.customName(builder, name), lore);
        }

        private ItemStack.Builder createCompletedOrderDisplay() {
            var firstCompletion = completions.getFirst();
            BazaarProduct product = BazaarProduct.byId(firstCompletion.getItemName());
            String name = product == null ? firstCompletion.getItemName() : product.displayName();

            List<Text> lore = new ArrayList<>();
            boolean isSell = isSellOrder();

            int totalQuantity = completions.stream().mapToInt(completion -> (int) completion.getQuantity()).sum();
            int items = completions.stream().mapToInt(CompletedBazaarTransaction::getClaimableItems).sum();
            double coins = completions.stream().mapToDouble(CompletedBazaarTransaction::getClaimableCoins).sum();

            lore.add(Text.key("gui_bazaar.orders.completed_label"));
            lore.add(Text.key("gui_bazaar.orders.completed_ready"));
            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.orders.completed_amount", totalQuantity));
            lore.add(Text.literal(" "));

            lore.add(Text.key("gui_bazaar.orders.completed_receive"));
            if (items > 0) {
                lore.add(Text.of("  ").append(Text.key("gui_bazaar.orders.completed_receive_items", items, name)));
            }
            if (coins > 0) {
                lore.add(Text.of("  ").append(Text.key("gui_bazaar.orders.completed_receive_coins", FORMATTER.format(coins))));
            }

            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.orders.completed_click"));

            return icon(product, Text.of("<a><l>{} </l><f>{}", isSell ? "SELL" : "BUY", name), lore);
        }

        private ItemStack.Builder createActiveOrderDisplay() {
            List<Text> lore = new ArrayList<>();
            boolean isSell = activeOrder.side() == BazaarConnector.OrderSide.SELL;
            BazaarProduct product = activeOrder.getProduct();

            lore.add(Text.key("gui_bazaar.orders.active_worth", FORMATTER.format(activeOrder.getTotalValue())));
            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.orders.active_order_amount", (int) activeOrder.amount()));
            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.orders.active_price_per_unit", FORMATTER.format(activeOrder.price())));
            lore.add(Text.literal(" "));
            lore.add(Text.key("gui_bazaar.orders.active_click"));

            return icon(product, Text.of(isSell ? "<6><l>{} </l><f>{}" : "<a><l>{} </l><f>{}",
                            activeOrder.side(), product == null ? activeOrder.itemName() : product.displayName()), lore);
        }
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
