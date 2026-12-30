package net.swofty.type.skyblockgeneric.foraging;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AxeThrowTest {
    @Test
    void throwsSweepHalfUnlessAxeTossIsActive() {
        assertEquals(0.5, AxeThrow.sweepMultiplier(false));
        assertEquals(1, AxeThrow.sweepMultiplier(true));
    }

    @Test
    void accessoriesShortenTheSecondBetweenThrows() {
        assertEquals(1_000, AxeThrow.cooldown(1));
        assertEquals(850, AxeThrow.cooldown(0.85));
    }

    @Test
    void tougherTreesGiveMoreExperience() {
        assertEquals(10, TreeGiftService.hotfExperience("FIG"));
        assertEquals(20, TreeGiftService.hotfExperience("MANGROVE"));
        assertEquals(30, TreeGiftService.hotfExperience("HELIX"));
    }
}
