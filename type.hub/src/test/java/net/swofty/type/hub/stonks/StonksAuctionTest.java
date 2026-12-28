package net.swofty.type.hub.stonks;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StonksAuctionTest {
    @Test
    void theRankDecidesOnTheStocks() {
        assertEquals(25, StonksAuction.stocksFor(1));
        assertEquals(25, StonksAuction.stocksFor(100));
        assertEquals(15, StonksAuction.stocksFor(101));
        assertEquals(10, StonksAuction.stocksFor(1_000));
        assertEquals(5, StonksAuction.stocksFor(2_500));
        assertEquals(2, StonksAuction.stocksFor(5_000));
        assertEquals(1, StonksAuction.stocksFor(5_001));
    }
}
