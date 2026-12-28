package net.swofty.type.skyblockgeneric.auction;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuctionRulesTest {
    private static final long HOUR = 3_600_000;

    @Test
    void creationFeesDependOnPriceAndKind() {
        assertEquals(50_000 + 20, AuctionRules.getCreationFee(1_000_000, HOUR, false));
        assertEquals(10_000 + 20, AuctionRules.getCreationFee(1_000_000, HOUR, true));
        assertEquals(1_000_000, AuctionRules.getCreationFee(50_000_000, 0, true));
        assertEquals(5_000_000, AuctionRules.getCreationFee(200_000_000, 0, true));
    }

    @Test
    void theClaimTaxNeverGoesBelowOneMillion() {
        assertEquals(900_000, AuctionRules.getProceeds(900_000));
        assertEquals(1_000_000, AuctionRules.getProceeds(1_005_000));
        assertEquals(9_900_000, AuctionRules.getProceeds(10_000_000));
    }
}
