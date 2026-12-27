package net.swofty.type.skyblockgeneric.item.set.impl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArmorSetStacksTest {
    private static final long DRAIN = 4000;

    @Test
    void gainsAtMostOneStackPerCooldownUpToTheMaximum() {
        ArmorSetStacks stacks = new ArmorSetStacks();
        assertTrue(stacks.gain(10_000, 500, DRAIN, 3));
        assertFalse(stacks.gain(10_499, 500, DRAIN, 3));
        for (int i = 1; i <= 5; i++) assertTrue(stacks.gain(10_000 + i * 500, 500, DRAIN, 3));
        assertEquals(3, stacks.current(12_500, DRAIN));
    }

    @Test
    void drainsOneStackForEveryDrainTimeWithoutAGain() {
        ArmorSetStacks stacks = new ArmorSetStacks();
        for (int i = 0; i < 3; i++) stacks.gain(i * 1000, 1000, DRAIN, 10);
        assertEquals(3, stacks.current(5_999, DRAIN));
        assertEquals(2, stacks.current(6_000, DRAIN));
        assertEquals(1, stacks.current(10_000, DRAIN));
        assertEquals(0, stacks.current(60_000, DRAIN));
        stacks.gain(60_000, 1000, DRAIN, 10);
        assertEquals(1, stacks.current(63_999, DRAIN));
    }

    @Test
    void consumesOnlyWhenEnoughStacksAreLeft() {
        ArmorSetStacks stacks = new ArmorSetStacks();
        for (int i = 0; i < 10; i++) stacks.gain(i, 0, DRAIN, 10);
        assertFalse(stacks.consume(11, 10, DRAIN));
        assertTrue(stacks.consume(10, 10, DRAIN));
        assertEquals(0, stacks.current(10, DRAIN));
    }
}
