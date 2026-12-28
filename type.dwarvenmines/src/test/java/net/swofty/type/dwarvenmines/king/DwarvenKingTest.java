package net.swofty.type.dwarvenmines.king;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DwarvenKingTest {
    @Test
    void everyKingReignsWithinSevenDays() {
        assertEquals(DwarvenKing.GRANDAN, DwarvenKing.reigningOn(1));
        assertEquals(DwarvenKing.BRAMMOR, DwarvenKing.reigningOn(2));
        assertEquals(DwarvenKing.EMMOR, DwarvenKing.reigningOn(7));
        Set<DwarvenKing> kings = EnumSet.noneOf(DwarvenKing.class);
        for (int day = 3; day < 10; day++) kings.add(DwarvenKing.reigningOn(day));
        assertEquals(EnumSet.allOf(DwarvenKing.class), kings);
    }

    @Test
    void theNameIsShownAsOnHypixel() {
        assertEquals("King Thormyr", DwarvenKing.THORMYR.getDisplayName());
    }
}
