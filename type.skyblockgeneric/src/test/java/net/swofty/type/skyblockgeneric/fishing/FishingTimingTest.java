package net.swofty.type.skyblockgeneric.fishing;

import net.swofty.commons.ServerType;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingTimingTest {
    private final Random random = new Random(1);

    @Test
    void fishingSpeedShortensTheWaitUntilTheIslandCap() {
        assertEquals(7.5, FishingTiming.averageApproachSeconds(0, 300), 1e-9);
        double previous = 7.5;
        for (int speed = 25; speed < 300; speed += 25) {
            double seconds = FishingTiming.averageApproachSeconds(speed, 300);
            assertTrue(seconds < previous && seconds > 0, "speed " + speed);
            previous = seconds;
        }
        assertEquals(0, FishingTiming.averageApproachSeconds(299.999, 300), 0.01);
        assertEquals(0, FishingTiming.approachTicks(300, 300, 0, random));
    }

    @Test
    void lureNarrowsTheSpreadOfTheWait() {
        for (int i = 0; i < 1000; i++) {
            int plain = FishingTiming.approachTicks(0, 300, 0, random);
            assertTrue(plain >= 75 && plain <= 290, "ticks " + plain);
            int lured = FishingTiming.approachTicks(0, 300, 6, random);
            assertTrue(lured >= 75 && lured <= 225, "ticks " + lured);
        }
    }

    @Test
    void quickBiteShortensTheCountdown() {
        for (int i = 0; i < 1000; i++) {
            int plain = FishingTiming.countdownTicks(0, random);
            assertTrue(plain >= 20 && plain <= 80, "ticks " + plain);
            int quick = FishingTiming.countdownTicks(5, random);
            assertTrue(quick >= 15 && quick <= 60, "ticks " + quick);
        }
    }

    @Test
    void islandsChangeTheSpeedCapAndSeaCreatureChance() {
        assertEquals(100, FishingStatistics.fishingSpeedCap(ServerType.SKYBLOCK_HUB));
        assertEquals(350, FishingStatistics.fishingSpeedCap(ServerType.SKYBLOCK_CRIMSON_ISLE));
        assertEquals(300, FishingStatistics.fishingSpeedCap(null));
        assertEquals(5, FishingStatistics.seaCreatureChance(20, ServerType.SKYBLOCK_ISLAND));
        assertEquals(20, FishingStatistics.seaCreatureChance(20, ServerType.SKYBLOCK_HUB));
    }
}
