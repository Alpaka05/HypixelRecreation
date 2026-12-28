package net.swofty.commons.skyblock.auctions;

import net.swofty.commons.skyblock.auctions.AuctionItem.BidResult;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuctionItemTest {
    private static final UUID FIRST = UUID.randomUUID();
    private static final UUID SECOND = UUID.randomUUID();

    @Test
    void aBuyItNowIsSoldOnce() {
        AuctionItem item = new AuctionItem(null, UUID.randomUUID(), 10_000, true, 500L);
        assertEquals(BidResult.TOO_LOW, item.placeBid(FIRST, 499, 0));
        assertEquals(BidResult.ACCEPTED, item.placeBid(FIRST, 500, 1));
        assertEquals(BidResult.ENDED, item.placeBid(SECOND, 500, 1));
        assertEquals(FIRST, item.getHighestBid().uuid());
        assertEquals(1, item.getBids().size());
    }

    @Test
    void everyBidHasToRaiseTheLastOne() {
        AuctionItem item = new AuctionItem(null, UUID.randomUUID(), 1_000_000, false, 1000L);
        assertEquals(BidResult.ACCEPTED, item.placeBid(FIRST, 1000, 0));
        assertEquals(1025, item.getMinimumBid());
        assertEquals(BidResult.TOO_LOW, item.placeBid(SECOND, 1024, 0));
        assertEquals(BidResult.ACCEPTED, item.placeBid(SECOND, 1025, 0));
        assertEquals(BidResult.ACCEPTED, item.placeBid(FIRST, 2000, 0));
        assertEquals(2000, item.getHighestBidOf(FIRST));
        assertEquals(1025, item.getHighestBidOf(SECOND));
    }

    @Test
    void onlyLateBidsExtendTheAuction() {
        AuctionItem item = new AuctionItem(null, UUID.randomUUID(), 600_000, false, 100L);
        item.placeBid(FIRST, 100, 0);
        assertEquals(600_000, item.getEndTime());
        item.placeBid(SECOND, 200, 590_000);
        assertEquals(710_000, item.getEndTime());
        assertEquals(BidResult.ENDED, item.placeBid(FIRST, 900, 710_000));
    }
}
