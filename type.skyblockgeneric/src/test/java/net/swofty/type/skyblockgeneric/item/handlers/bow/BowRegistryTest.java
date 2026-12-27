package net.swofty.type.skyblockgeneric.item.handlers.bow;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BowRegistryTest {
    @Test
    void hurricaneBowGainsArrowsWithKills() {
        assertArrayEquals(new float[]{0}, BowRegistry.hurricaneAngles(19));
        assertArrayEquals(new float[]{0, 7.5F}, BowRegistry.hurricaneAngles(20));
        assertArrayEquals(new float[]{0, 7.5F, -7.5F, 15, -15}, BowRegistry.hurricaneAngles(250));
    }

    @Test
    void hurricaneBowStopsUpgradingAtItsLastTier() {
        assertEquals(20, BowRegistry.nextHurricaneUpgrade(0));
        assertEquals(250, BowRegistry.nextHurricaneUpgrade(249));
        assertNull(BowRegistry.nextHurricaneUpgrade(250));
    }
}
