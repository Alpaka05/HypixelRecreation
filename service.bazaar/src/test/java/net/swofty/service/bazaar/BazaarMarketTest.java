package net.swofty.service.bazaar;

import net.swofty.commons.skyblock.bazaar.BazaarTransaction;
import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import net.swofty.service.bazaar.BazaarMarket.CancelResult;
import net.swofty.service.bazaar.BazaarMarket.LimitOrder;
import net.swofty.service.bazaar.BazaarMarket.LimitOrder.Side;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BazaarMarketTest {
    private static final UUID ALICE = UUID.randomUUID();
    private static final UUID BOB = UUID.randomUUID();
    private static final UUID CAROL = UUID.randomUUID();
    private static final UUID PROFILE = UUID.randomUUID();

    private final Map<UUID, Double> stored = new HashMap<>();
    private final List<BazaarTransaction> transactions = new ArrayList<>();
    private final BazaarMarket market = new BazaarMarket(new OrderRepository() {
        @Override
        public void saveNew(LimitOrder order) {
            stored.put(order.orderId, order.remaining);
        }

        @Override
        public void updateRemaining(UUID id, double remaining) {
            stored.computeIfPresent(id, (_, _) -> remaining);
        }

        @Override
        public void delete(UUID id) {
            stored.remove(id);
        }
    }, new BazaarPropagator() {
        @Override
        public void propagate(BazaarTransaction transaction) {
            transactions.add(transaction);
        }
    });

    private static LimitOrder order(UUID owner, Side side, double price, double quantity) {
        return new LimitOrder(UUID.randomUUID(), "BLAZE_ROD", owner, PROFILE, side, price,
                BazaarMarket.DEFAULT_TAX_RATE, quantity, Instant.now());
    }

    private LimitOrder place(UUID owner, Side side, double price, double quantity) {
        LimitOrder order = order(owner, side, price, quantity);
        assertNull(market.submit(order, false, BazaarMarket.DEFAULT_ORDER_LIMIT));
        return order;
    }

    private List<SuccessfulBazaarTransaction> trades() {
        return transactions.stream().filter(SuccessfulBazaarTransaction.class::isInstance)
                .map(SuccessfulBazaarTransaction.class::cast).toList();
    }

    private List<OrderExpiredBazaarTransaction> returned() {
        return transactions.stream().filter(OrderExpiredBazaarTransaction.class::isInstance)
                .map(OrderExpiredBazaarTransaction.class::cast).toList();
    }

    @Test
    void instantBuyWalksTheCheapestOffersAndReturnsTheRest() {
        place(ALICE, Side.SELL, 12, 5);
        place(ALICE, Side.SELL, 10, 5);

        LimitOrder buy = order(BOB, Side.BUY, 11, 8);
        assertNull(market.submit(buy, true, 0));

        assertEquals(1, trades().size());
        assertEquals(10, trades().getFirst().actualPricePerUnit());
        assertEquals(5, trades().getFirst().quantity());
        assertEquals(5, trades().getFirst().priceImprovement());
        assertEquals(3, returned().getFirst().remainingQty());
        assertTrue(market.getBuyOrders("BLAZE_ROD").isEmpty());
    }

    @Test
    void instantSellIsPaidThePriceOfTheBuyOrder() {
        LimitOrder buy = place(ALICE, Side.BUY, 100, 10);

        assertNull(market.submit(order(BOB, Side.SELL, 0, 4), true, 0));

        assertEquals(100, trades().getFirst().actualPricePerUnit());
        assertEquals(400 * 0.0125, trades().getFirst().taxTaken(), 1e-9);
        assertEquals(6, stored.get(buy.orderId));
        assertTrue(returned().isEmpty());
    }

    @Test
    void ownOffersDoNotBlockOtherPlayers() {
        place(ALICE, Side.SELL, 10, 5);
        place(ALICE, Side.BUY, 11, 5);
        assertTrue(trades().isEmpty());

        place(BOB, Side.BUY, 10, 5);

        assertEquals(BOB, trades().getFirst().buyer());
        assertEquals(1, market.getBuyOrders("BLAZE_ROD").size());
    }

    @Test
    void cancellingReturnsOnlyWhatIsLeftAndOnlyOnce() {
        LimitOrder sell = place(ALICE, Side.SELL, 10, 10);
        place(BOB, Side.BUY, 10, 4);

        assertEquals(CancelResult.FILLED, market.cancel(sell.orderId, CAROL, PROFILE));
        assertEquals(CancelResult.CANCELLED, market.cancel(sell.orderId, ALICE, PROFILE));
        assertEquals(CancelResult.FILLED, market.cancel(sell.orderId, ALICE, PROFILE));

        assertEquals(1, returned().size());
        assertEquals(6, returned().getFirst().remainingQty());
        assertTrue(stored.isEmpty());
    }

    @Test
    void anOrderCancelledBeforeItArrivesIsRejected() {
        LimitOrder late = order(ALICE, Side.BUY, 10, 1);
        assertEquals(CancelResult.UNKNOWN, market.cancel(late.orderId, ALICE, PROFILE));
        assertNotNull(market.submit(late, false, 14));
        assertTrue(market.getBuyOrders("BLAZE_ROD").isEmpty());
    }

    @Test
    void ordersAboveTheLimitAreRejectedAndRefundable() {
        place(ALICE, Side.BUY, 1, 1);
        LimitOrder second = order(ALICE, Side.BUY, 1, 1);
        assertNotNull(market.submit(second, false, 1));
        assertEquals(CancelResult.UNKNOWN, market.cancel(second.orderId, ALICE, PROFILE));
    }

    @Test
    void ordersExpireAfterSevenDays() {
        place(ALICE, Side.BUY, 10, 3);
        market.expireOldOrders(Instant.now().plus(Duration.ofDays(6)));
        assertTrue(returned().isEmpty());
        market.expireOldOrders(Instant.now().plus(Duration.ofDays(8)));
        assertEquals("BUY", returned().getFirst().side());
        assertEquals(3, returned().getFirst().remainingQty());
        assertTrue(stored.isEmpty());
    }

    @Test
    void concurrentOrdersNeitherCreateNorLoseItems() throws InterruptedException {
        CountDownLatch done = new CountDownLatch(200);
        for (int i = 0; i < 200; i++) {
            Side side = i % 2 == 0 ? Side.BUY : Side.SELL;
            UUID owner = side == Side.BUY ? ALICE : BOB;
            Thread.startVirtualThread(() -> {
                market.submit(order(owner, side, 10, 3), false, Integer.MAX_VALUE);
                done.countDown();
            });
        }
        done.await();
        assertEquals(300, trades().stream().mapToDouble(SuccessfulBazaarTransaction::quantity).sum());
        assertTrue(stored.isEmpty());
    }
}
