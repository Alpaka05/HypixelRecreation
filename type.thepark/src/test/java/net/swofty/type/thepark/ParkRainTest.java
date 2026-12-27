package net.swofty.type.thepark;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParkRainTest {
    private static final long NOW = 1_000_000L;
    private static final long MINUTE = 60_000L;

    @Test
    void rainStartsNowAndStacksUpToHalfAnHour() {
        assertEquals(NOW + MINUTE, ParkRain.extend(0L, NOW));
        assertEquals(NOW + 3 * MINUTE, ParkRain.extend(NOW + 2 * MINUTE, NOW));
        assertEquals(NOW + 30 * MINUTE, ParkRain.extend(NOW + 29 * MINUTE, NOW));
        assertEquals(NOW + 30 * MINUTE, ParkRain.extend(NOW + 30 * MINUTE, NOW));
    }
}
