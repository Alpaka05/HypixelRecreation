package net.swofty.type.skyblockgeneric.region;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class VolcanoEruptionTest {
    private static final long MINUTE = 60_000L;
    private static final long INTERVAL = 125 * MINUTE;

    @Test
    void eruptsOnceEveryIntervalAndNotAtServerStart() {
        assertFalse(VolcanoEruption.isErupting(0, INTERVAL, 1));
        assertFalse(VolcanoEruption.isErupting(INTERVAL - 1, INTERVAL, 1));
        for (int eruption = 1; eruption < 50; eruption++) {
            long start = eruption * INTERVAL;
            assertTrue(VolcanoEruption.isErupting(start, INTERVAL, 1));
            assertTrue(VolcanoEruption.isErupting(start + 4 * MINUTE - 1, INTERVAL, 1));
            assertFalse(VolcanoEruption.isErupting(start + 10 * MINUTE, INTERVAL, 1));
        }
    }

    @ParameterizedTest
    @CsvSource({"0,4", "27.11,4", "27.13,5", "50.88,6", "71.22,7", "88.17,8", "94.95,9", "98.34,10", "99.999,10"})
    void durationFollowsTheExplosivity(double roll, int minutes) {
        assertEquals(minutes, VolcanoEruption.durationMinutes(roll));
    }
}
