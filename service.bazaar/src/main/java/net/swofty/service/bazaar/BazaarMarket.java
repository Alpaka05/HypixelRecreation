package net.swofty.service.bazaar;

import net.swofty.commons.protocol.objects.bazaar.BazaarGetPricesProtocol.Prices;
import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import org.tinylog.Logger;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BazaarMarket {
    public static final double DEFAULT_TAX_RATE = 0.0125;
    public static final int DEFAULT_ORDER_LIMIT = 14;
    private static final Duration ORDER_LIFETIME = Duration.ofDays(7);

    private static final BazaarMarket INSTANCE = new BazaarMarket(new OrderRepository(), new BazaarPropagator());

    private final OrderRepository repository;
    private final BazaarPropagator propagator;
    private final Map<UUID, LimitOrder> orders = new HashMap<>();
    private final Set<UUID> seenOrders = new HashSet<>();

    BazaarMarket(OrderRepository repository, BazaarPropagator propagator) {
        this.repository = repository;
        this.propagator = propagator;
    }

    public static BazaarMarket get() {
        return INSTANCE;
    }

    public static class LimitOrder {
        public enum Side { BUY, SELL }

        public final UUID orderId;
        public final String itemName;
        public final UUID owner;
        public final UUID profileUuid;
        public final Side side;
        public final double originalPrice;
        public final double taxRate;
        public double remaining;
        public final Instant ts;

        public LimitOrder(UUID orderId, String itemName, UUID owner, UUID profileUuid, Side side, double price,
                          double taxRate, double remaining, Instant ts) {
            this.orderId = orderId;
            this.itemName = itemName;
            this.owner = owner;
            this.profileUuid = profileUuid;
            this.side = side;
            this.originalPrice = price;
            this.taxRate = taxRate;
            this.remaining = remaining;
            this.ts = ts;
        }

        private boolean crosses(LimitOrder other) {
            return side == Side.BUY ? originalPrice >= other.originalPrice : originalPrice <= other.originalPrice;
        }
    }

    void start() {
        for (LimitOrder order : repository.loadAll()) {
            orders.put(order.orderId, order);
            seenOrders.add(order.orderId);
        }
        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            try {
                expireOldOrders(Instant.now());
            } catch (Exception e) {
                Logger.error(e, "Failed to expire bazaar orders");
            }
        }, 0, 1, TimeUnit.HOURS);
    }

    /**
     * Fills the order against the book. An instant order never rests in the book, its unfilled part is returned.
     *
     * @return null on success, otherwise the reason why the order was rejected
     */
    public synchronized String submit(LimitOrder order, boolean instant, int orderLimit) {
        if (seenOrders.contains(order.orderId)) return "Order already submitted";
        if (!(order.remaining > 0) || !Double.isFinite(order.originalPrice) || order.originalPrice < 0) {
            return "Invalid order";
        }
        if (!instant && getOrders(order.owner, order.profileUuid).size() >= orderLimit) return "Order limit reached";

        seenOrders.add(order.orderId);
        orders.put(order.orderId, order);
        if (!instant) repository.saveNew(order);
        match(order);
        if (instant && order.remaining > 0) close(order);
        return null;
    }

    public enum CancelResult { CANCELLED, FILLED, UNKNOWN }

    public synchronized CancelResult cancel(UUID orderId, UUID owner, UUID profile) {
        LimitOrder order = orders.get(orderId);
        if (order == null) {
            // Remembering the id rejects the order in case its submission is still on the way
            return seenOrders.add(orderId) ? CancelResult.UNKNOWN : CancelResult.FILLED;
        }
        if (!order.owner.equals(owner) || !order.profileUuid.equals(profile)) return CancelResult.FILLED;
        close(order);
        return CancelResult.CANCELLED;
    }

    public synchronized List<LimitOrder> getBuyOrders(String item) {
        return book(item, LimitOrder.Side.BUY);
    }

    public synchronized List<LimitOrder> getSellOrders(String item) {
        return book(item, LimitOrder.Side.SELL);
    }

    public synchronized List<LimitOrder> getOrders(UUID owner, UUID profile) {
        return orders.values().stream()
                .filter(order -> order.owner.equals(owner) && order.profileUuid.equals(profile))
                .sorted(Comparator.comparing(order -> order.ts))
                .toList();
    }

    public synchronized Map<String, Prices> getPrices() {
        Map<String, Prices> prices = new HashMap<>();
        for (LimitOrder order : orders.values()) {
            Prices own = order.side == LimitOrder.Side.SELL
                    ? new Prices(order.originalPrice, 0) : new Prices(0, order.originalPrice);
            prices.merge(order.itemName, own, (a, b) -> new Prices(
                    a.bestAsk() == 0 || b.bestAsk() == 0 ? a.bestAsk() + b.bestAsk() : Math.min(a.bestAsk(), b.bestAsk()),
                    Math.max(a.bestBid(), b.bestBid())));
        }
        return prices;
    }

    private List<LimitOrder> book(String item, LimitOrder.Side side) {
        Comparator<LimitOrder> byPrice = Comparator.comparingDouble(order -> order.originalPrice);
        if (side == LimitOrder.Side.BUY) byPrice = byPrice.reversed();
        return orders.values().stream()
                .filter(order -> order.side == side && order.itemName.equals(item))
                .sorted(byPrice.thenComparing(order -> order.ts))
                .toList();
    }

    private void match(LimitOrder incoming) {
        LimitOrder.Side opposite = incoming.side == LimitOrder.Side.BUY ? LimitOrder.Side.SELL : LimitOrder.Side.BUY;
        for (LimitOrder resting : book(incoming.itemName, opposite)) {
            if (incoming.remaining <= 0 || !incoming.crosses(resting)) return;
            if (resting.owner.equals(incoming.owner)) continue;

            LimitOrder buy = incoming.side == LimitOrder.Side.BUY ? incoming : resting;
            LimitOrder sell = incoming.side == LimitOrder.Side.BUY ? resting : incoming;
            double quantity = Math.min(buy.remaining, sell.remaining);
            double price = resting.originalPrice;

            propagator.propagate(new SuccessfulBazaarTransaction(
                    incoming.itemName,
                    buy.owner, buy.profileUuid,
                    sell.owner, sell.profileUuid,
                    price, buy.originalPrice,
                    quantity, price * quantity * sell.taxRate, (buy.originalPrice - price) * quantity,
                    buy.orderId, sell.orderId,
                    Instant.now()
            ));
            fill(buy, quantity);
            fill(sell, quantity);
        }
    }

    private void fill(LimitOrder order, double quantity) {
        order.remaining -= quantity;
        if (order.remaining > 0) {
            repository.updateRemaining(order.orderId, order.remaining);
            return;
        }
        orders.remove(order.orderId);
        repository.delete(order.orderId);
    }

    private void close(LimitOrder order) {
        propagator.propagate(new OrderExpiredBazaarTransaction(
                order.orderId, order.itemName, order.owner, order.profileUuid, order.side.name(),
                order.originalPrice, order.remaining, Instant.now()
        ));
        orders.remove(order.orderId);
        repository.delete(order.orderId);
    }

    synchronized void expireOldOrders(Instant now) {
        Instant cutoff = now.minus(ORDER_LIFETIME);
        for (LimitOrder order : new ArrayList<>(orders.values())) {
            if (order.ts.isBefore(cutoff)) close(order);
        }
    }
}
