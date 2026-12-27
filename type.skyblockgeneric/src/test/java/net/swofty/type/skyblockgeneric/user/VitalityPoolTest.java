package net.swofty.type.skyblockgeneric.user;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;

class VitalityPoolTest {
    @Test
    void refillsFivePercentOfTheMaximumPerSecond() {
        AtomicLong clock = new AtomicLong(1_000);
        VitalityPool pool = new VitalityPool(clock::get);
        assertFalse(pool.hasBeenUsed());
        for (int cast = 0; cast < 4; cast++) assertTrue(pool.spend(100, 25));
        assertTrue(pool.hasBeenUsed());
        assertFalse(pool.spend(100, 25));

        clock.addAndGet(4_000);
        assertEquals(20, pool.available(100), 1e-6);
        assertFalse(pool.spend(100, 25));
        clock.addAndGet(1_000);
        assertTrue(pool.spend(100, 25));

        clock.addAndGet(60_000);
        assertEquals(100, pool.available(100), 1e-6);
        assertEquals(160, pool.available(160), 1e-6);
    }
}
