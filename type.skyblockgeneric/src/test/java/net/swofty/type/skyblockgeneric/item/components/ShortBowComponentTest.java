package net.swofty.type.skyblockgeneric.item.components;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShortBowComponentTest {
    @Test
    void attackSpeedShortensTheShotCooldownInSteps() {
        assertEquals(10, ShortBowComponent.ticksPerShot(0));
        assertEquals(10, ShortBowComponent.ticksPerShot(11));
        assertEquals(9, ShortBowComponent.ticksPerShot(12));
        assertEquals(8, ShortBowComponent.ticksPerShot(41));
        assertEquals(5, ShortBowComponent.ticksPerShot(100));
    }
}
