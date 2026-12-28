package net.swofty.type.skyblockgeneric.foraging;

import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AgathaContestTest {
    @Test
    void theHighestReachedBracketCounts() {
        assertNull(AgathaContest.Bracket.of(24.9));
        assertEquals(AgathaContest.Bracket.COMMON, AgathaContest.Bracket.of(25));
        assertEquals(AgathaContest.Bracket.LEGENDARY, AgathaContest.Bracket.of(4_999));
        assertEquals(45, AgathaContest.Bracket.of(20_000).coupons);
    }

    @Test
    void treasuresCountMoreThanOtherCatches() {
        CatchPayload log = new CatchPayload.Item("FIG_LOG", 1, 0, false);
        CatchPayload treasure = new CatchPayload.Item("FIG_LOG", 1, 0, true);
        assertEquals(4, AgathaContest.points(log));
        assertEquals(25, AgathaContest.points(treasure));
        assertEquals(25, AgathaContest.points(new CatchPayload.Multi(List.of(log, treasure))));
    }
}
