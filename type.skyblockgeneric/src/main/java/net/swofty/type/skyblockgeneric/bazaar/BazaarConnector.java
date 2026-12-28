package net.swofty.type.skyblockgeneric.bazaar;

import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.commons.ServiceType;
import net.swofty.commons.protocol.objects.bazaar.BazaarBuyProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarCancelProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetItemProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPendingOrdersProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPendingTransactionsProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPendingTransactionsProtocol.PendingTransactionInfo;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.Prices;
import net.swofty.commons.protocol.objects.bazaar.BazaarProcessPendingTransactionsProtocol;
import net.swofty.commons.protocol.objects.bazaar.BazaarSellProtocol;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.CompletedBazaarTransaction;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.json.JSONObject;
import org.tinylog.Logger;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class BazaarConnector {
    private final SkyBlockPlayer player;
    private final ProxyService bazaarService;
    private final Set<UUID> settledOrders = ConcurrentHashMap.newKeySet();
    private static final double INSTANT_BUY_TOLERANCE = 1.04;
    private static final double BASE_TAX_RATE = 0.0125;
    private static final int BASE_ORDER_LIMIT = 14;
    private static final DecimalFormat FORMATTER = new DecimalFormat("#,###.##");

    public BazaarConnector(SkyBlockPlayer player) {
        this.player = player;
        this.bazaarService = new ProxyService(ServiceType.BAZAAR);
    }

    private UUID getPlayerProfileUUID() {
        return player.getProfiles().getCurrentlySelected();
    }

    public CompletableFuture<List<BazaarOrder>> getPendingOrders() {
        return bazaarService.handleRequest(new BazaarGetPendingOrdersProtocol(),
                        new BazaarGetPendingOrdersProtocol.BazaarGetPendingOrdersMessage(player.getUuid(), getPlayerProfileUUID()))
                .thenApply(response -> response.orders().stream()
                        .map(order -> new BazaarOrder(
                                order.orderId(),
                                order.itemName(),
                                OrderSide.valueOf(order.side()),
                                order.price(),
                                order.amount(),
                                order.profileUUID()
                        ))
                        .toList());
    }

    /**
     * Whatever is left of the order is paid out as soon as the service has closed it.
     */
    public CompletableFuture<Boolean> cancelOrder(UUID orderId) {
        settledOrders.add(orderId);
        return requestCancel(orderId)
                .thenCompose(response -> processAllPendingTransactions().thenApply(_ -> response.success()));
    }

    private CompletableFuture<BazaarCancelProtocol.CancelResponse> requestCancel(UUID orderId) {
        return bazaarService.handleRequest(new BazaarCancelProtocol(),
                new BazaarCancelProtocol.CancelMessage(orderId, player.getUuid(), getPlayerProfileUUID()));
    }

    public CompletableFuture<Map<String, Prices>> getPrices() {
        return bazaarService.handleRequest(new BazaarGetPricesProtocol(), new BazaarGetPricesProtocol.BazaarGetPricesMessage())
                .thenApply(BazaarGetPricesProtocol.BazaarGetPricesResponse::prices);
    }

    public CompletableFuture<BazaarItemData> getItemData(BazaarProduct product) {
        return bazaarService.handleRequest(new BazaarGetItemProtocol(), new BazaarGetItemProtocol.BazaarGetItemMessage(product.id()))
                .thenApply(response -> new BazaarItemData(response.itemName(),
                        response.buyOrders().stream().map(MarketOrder::of).toList(),
                        response.sellOrders().stream().map(MarketOrder::of).toList()));
    }

    public CompletableFuture<BazaarStatistics> getItemStatistics(ItemType itemType) {
        return getItemStatistics(BazaarProduct.of(itemType));
    }

    public CompletableFuture<BazaarStatistics> getItemStatistics(BazaarProduct product) {
        return getItemData(product).thenApply(data -> {
            var buyStats = calculateStatistics(data.buyOrders());
            var sellStats = calculateStatistics(data.sellOrders());
            return new BazaarStatistics(
                    buyStats.highestPrice(),
                    buyStats.lowestPrice(),
                    buyStats.averagePrice(),
                    sellStats.lowestPrice(),
                    sellStats.highestPrice(),
                    sellStats.averagePrice()
            );
        });
    }

    public CompletableFuture<BazaarResult> createBuyOrder(BazaarProduct product, double pricePerUnit, int quantity) {
        return buy(product, pricePerUnit, quantity, false);
    }

    public CompletableFuture<BazaarResult> createSellOrder(BazaarProduct product, double pricePerUnit, int quantity) {
        if (!product.take(player, quantity)) {
            return failed("You don't have enough " + product.displayName() + "!");
        }
        return sell(product, pricePerUnit, quantity, false, () -> product.give(player, quantity));
    }

    public CompletableFuture<BazaarResult> instantBuy(ItemType itemType, int quantity) {
        return instantBuy(BazaarProduct.of(itemType), quantity);
    }

    public CompletableFuture<BazaarResult> instantBuy(BazaarProduct product, int quantity) {
        return getItemData(product).thenCompose(data -> {
            double worstPrice = priceForQuantity(data, quantity);
            if (worstPrice <= 0) return failed("No sell offers available!");
            if (quantity > product.maximumFitting(player)) return failed("Not enough inventory space!");
            return buy(product, worstPrice * INSTANT_BUY_TOLERANCE, quantity, true);
        });
    }

    public CompletableFuture<BazaarResult> instantBuy(ItemType itemType, int quantity, double maximumPrice) {
        BazaarProduct product = BazaarProduct.of(itemType);
        if (quantity > product.maximumFitting(player)) return failed("Not enough inventory space!");
        return buy(product, maximumPrice, quantity, true);
    }

    /** Buys several items into the inventory, stops at the first failure and completes on the player's thread. */
    public CompletableFuture<BazaarResult> instantBuyAll(Map<ItemType, Integer> quantities, Map<ItemType, Double> maximumPrices) {
        CompletableFuture<BazaarResult> purchases = CompletableFuture.completedFuture(new BazaarResult(true, ""));
        for (Map.Entry<ItemType, Integer> entry : quantities.entrySet()) {
            purchases = purchases.thenCompose(result -> result.success()
                    ? instantBuy(entry.getKey(), entry.getValue(), maximumPrices.get(entry.getKey()))
                    : CompletableFuture.completedFuture(result));
        }
        CompletableFuture<BazaarResult> finished = new CompletableFuture<>();
        purchases.exceptionally(exception -> {
            Logger.error(exception, "Failed to buy {} for {}", quantities, player.getUuid());
            return new BazaarResult(false, "The Bazaar did not respond!");
        }).thenAccept(result -> player.scheduler().scheduleNextTick(() -> finished.complete(result)));
        return finished;
    }

    public boolean isTraded(ItemType itemType) {
        return BazaarRegistry.getProduct(itemType.name()) != null;
    }

    /** The most an instant buy costs per unit and how many units other players offer up to that price. */
    public CompletableFuture<InstantBuyOffer> getInstantBuyOffer(ItemType itemType) {
        return getItemData(BazaarProduct.of(itemType)).thenApply(data -> {
            List<MarketOrder> offers = data.sellOrders().stream()
                    .filter(order -> !order.playerUUID().equals(player.getUuid())).toList();
            double price = INSTANT_BUY_TOLERANCE * offers.stream().mapToDouble(MarketOrder::price).min().orElse(0);
            double supply = offers.stream().filter(order -> order.price() <= price).mapToDouble(MarketOrder::amount).sum();
            return new InstantBuyOffer(price, supply);
        });
    }

    /**
     * @return the price of the last offer an instant buy of that size would reach, 0 without offers
     */
    public double priceForQuantity(BazaarItemData data, int quantity) {
        double price = 0;
        double left = quantity;
        for (MarketOrder offer : data.sellOrders()) {
            if (left <= 0) break;
            if (offer.playerUUID().equals(player.getUuid())) continue;
            price = offer.price();
            left -= offer.amount();
        }
        return price;
    }

    public CompletableFuture<BazaarResult> instantSell(BazaarProduct product, int quantity) {
        return getItemData(product).thenCompose(data -> {
            if (!data.hasBuyOrders()) return failed("No buy orders available!");
            if (!product.take(player, quantity)) return failed("You don't have enough " + product.displayName() + "!");
            return sell(product, 0, quantity, true, () -> product.give(player, quantity));
        });
    }

    public CompletableFuture<BazaarResult> instantSellFromSacks(BazaarProduct product, int quantity) {
        if (player.getSackItems().getAmount(product.itemType()) < quantity) return failed("Your sacks changed!");
        player.getSackItems().decrease(product.itemType(), quantity);
        return sell(product, 0, quantity, true, () -> player.getSackItems().increase(product.itemType(), quantity));
    }

    private CompletableFuture<BazaarResult> buy(BazaarProduct product, double price, int quantity, boolean instant) {
        double cost = price * quantity;
        if (cost > player.getCoins()) return failed("Need " + FORMATTER.format(cost) + " coins!");
        player.removeCoins(cost);

        UUID orderId = UUID.randomUUID();
        var message = new BazaarBuyProtocol.BazaarBuyMessage(product.id(), quantity, price, player.getUuid(),
                getPlayerProfileUUID(), orderId, instant, getTaxRate(), getOrderLimit());
        return submit(orderId, instant, bazaarService.handleRequest(new BazaarBuyProtocol(), message)
                .thenApply(response -> response.success() ? null : response.error()), () -> player.addCoins(cost));
    }

    private CompletableFuture<BazaarResult> sell(BazaarProduct product, double price, int quantity, boolean instant,
                                                 Runnable refund) {
        UUID orderId = UUID.randomUUID();
        var message = new BazaarSellProtocol.BazaarSellMessage(product.id(), quantity, price, player.getUuid(),
                getPlayerProfileUUID(), orderId, instant, getTaxRate(), getOrderLimit());
        return submit(orderId, instant, bazaarService.handleRequest(new BazaarSellProtocol(), message)
                .thenApply(response -> response.success() ? null : response.error()), refund);
    }

    private CompletableFuture<BazaarResult> submit(UUID orderId, boolean instant, CompletableFuture<String> request,
                                                   Runnable refund) {
        if (instant) settledOrders.add(orderId);
        return request.exceptionally(_ -> "The Bazaar did not respond!").thenCompose(error -> {
            if (error == null) {
                return processAllPendingTransactions().thenApply(_ -> new BazaarResult(true, "Order placed!"));
            }
            settledOrders.add(orderId);
            return requestCancel(orderId)
                    .thenApply(BazaarCancelProtocol.CancelResponse::knownOrder)
                    .exceptionally(_ -> false)
                    .thenCompose(known -> {
                        if (!known) refund.run();
                        return processAllPendingTransactions().thenApply(_ -> new BazaarResult(false, error));
                    });
        });
    }

    private static CompletableFuture<BazaarResult> failed(String message) {
        return CompletableFuture.completedFuture(new BazaarResult(false, message));
    }

    public double getTaxRate() {
        return BASE_TAX_RATE - 0.00125 * CommunityUpgrades.getLevel(player, CommunityUpgrade.BAZAAR_FLIPPER);
    }

    public int getOrderLimit() {
        return BASE_ORDER_LIMIT + 7 * CommunityUpgrades.getLevel(player, CommunityUpgrade.BAZAAR_FLIPPER);
    }

    public CompletableFuture<Boolean> isOnline() {
        return bazaarService.isOnline();
    }

    public CompletableFuture<Void> processAllPendingTransactions() {
        return bazaarService.handleRequest(new BazaarGetPendingTransactionsProtocol(),
                        new BazaarGetPendingTransactionsProtocol.BazaarGetPendingTransactionsMessage(player.getUuid(), getPlayerProfileUUID()))
                .thenCompose(response -> {
                    List<String> received = receive(response.transactions());
                    if (received.isEmpty()) return CompletableFuture.completedFuture(null);
                    return bazaarService.handleRequest(new BazaarProcessPendingTransactionsProtocol(),
                                    new BazaarProcessPendingTransactionsProtocol.BazaarProcessPendingTransactionsMessage(
                                            player.getUuid(), getPlayerProfileUUID(), received))
                            .<Void>thenApply(_ -> null);
                })
                .exceptionally(exception -> {
                    Logger.debug(exception, "Could not collect bazaar transactions of {}", player.getUsername());
                    return null;
                });
    }

    /**
     * The service hands out a transaction until it is acknowledged, so its id decides whether it is new.
     */
    private List<String> receive(List<PendingTransactionInfo> pending) {
        List<String> received = new ArrayList<>();
        Map<UUID, List<CompletedBazaarTransaction>> settled = new LinkedHashMap<>();
        for (PendingTransactionInfo info : pending) {
            var transaction = BazaarAwarder.read(player, info.id(), info.transactionType(), new JSONObject(info.transactionData()));
            if (transaction == null) continue;
            received.add(info.id());
            if (!BazaarAwarder.getTransactions(player).addTransaction(transaction)) continue;
            if (settledOrders.contains(transaction.getRelatedOrderId())) {
                settled.computeIfAbsent(transaction.getRelatedOrderId(), _ -> new ArrayList<>()).add(transaction);
            } else {
                BazaarAwarder.announce(player, transaction);
            }
        }
        if (!received.isEmpty()) BazaarAwarder.save(player);
        settled.values().forEach(this::settle);
        return received;
    }

    private void settle(List<CompletedBazaarTransaction> transactions) {
        BazaarProduct product = BazaarProduct.byId(transactions.getFirst().getItemName());
        String name = product == null ? transactions.getFirst().getItemName() : product.displayName();
        int bought = 0;
        int sold = 0;
        int returned = 0;
        double spent = 0;
        double earned = 0;
        double refunded = 0;
        for (CompletedBazaarTransaction transaction : transactions) {
            int quantity = (int) transaction.getQuantity();
            switch (transaction.getType()) {
                case BUY_COMPLETED -> {
                    bought += quantity;
                    spent += quantity * transaction.getPricePerUnit();
                }
                case SELL_COMPLETED -> {
                    sold += quantity;
                    earned += transaction.getClaimableCoins();
                }
                case SELL_ORDER_EXPIRED -> returned += quantity;
                case BUY_ORDER_EXPIRED -> refunded += transaction.getClaimableCoins();
                case REFUND -> {
                }
            }
        }
        BazaarAwarder.claim(player, transactions);
        if (bought > 0) player.sendMessage("<6>[Bazaar] <7>Bought <a>{:,}<7>x {} <7>for <6>{} coins<7>!", bought, name, FORMATTER.format(spent));
        if (sold > 0) player.sendMessage("<6>[Bazaar] <7>Sold <a>{:,}<7>x {} <7>for <6>{} coins<7>!", sold, name, FORMATTER.format(earned));
        if (returned > 0) player.sendMessage("<6>[Bazaar] <7>Refunded <a>{:,}<7>x {}<7>!", returned, name);
        if (refunded > 0) player.sendMessage("<6>[Bazaar] <7>Refunded <6>{} coins<7>!", FORMATTER.format(refunded));
        player.playSuccessSound();
    }

    private static OrderStatistics calculateStatistics(List<MarketOrder> orders) {
        var prices = orders.stream().mapToDouble(MarketOrder::price).summaryStatistics();
        return prices.getCount() == 0 ? new OrderStatistics(0, 0, 0)
                : new OrderStatistics(prices.getMax(), prices.getMin(), prices.getAverage());
    }

    public enum OrderSide {
        BUY, SELL
    }

    public record BazaarOrder(
            UUID orderId,
            String itemName,
            OrderSide side,
            double price,
            double amount,
            UUID profileUUID
    ) {
        public BazaarProduct getProduct() {
            return BazaarProduct.byId(itemName);
        }

        public double getTotalValue() {
            return price * amount;
        }
    }

    public record MarketOrder(
            UUID playerUUID,
            UUID profileUUID,
            double price,
            double amount
    ) {
        private static MarketOrder of(BazaarGetItemProtocol.OrderRecord order) {
            return new MarketOrder(order.playerUUID(), order.profileUUID(), order.price(), order.amount());
        }
    }

    public record BazaarItemData(
            String itemName,
            List<MarketOrder> buyOrders,
            List<MarketOrder> sellOrders
    ) {
        public BazaarProduct getProduct() {
            return BazaarProduct.byId(itemName);
        }

        public boolean hasBuyOrders() {
            return !buyOrders.isEmpty();
        }

        public boolean hasSellOrders() {
            return !sellOrders.isEmpty();
        }
    }

    public record BazaarStatistics(
            double bestBid,
            double worstBid,
            double averageBid,
            double bestAsk,
            double worstAsk,
            double averageAsk
    ) {}

    public record InstantBuyOffer(double pricePerUnit, double supply) {}

    public record BazaarResult(
            boolean success,
            String message
    ) {}

    private record OrderStatistics(
            double highestPrice,
            double lowestPrice,
            double averagePrice
    ) {}
}