package net.swofty.type.skyblockgeneric.slayer;

import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ZombieMiniBossesTest {
    @Test
    void everyTierBringsItsOwnMiniBosses() {
        assertNull(ZombieMiniBosses.roll(SlayerTier.II, 0.5, 5_000, 0, 0));
        assertEquals(Kind.REVENANT_SYCOPHANT, ZombieMiniBosses.roll(SlayerTier.III, 0.5, 5_000, 0, 0));
        assertEquals(Kind.REVENANT_CHAMPION, ZombieMiniBosses.roll(SlayerTier.IV, 0.5, 5_000, 0, 0.5));
        assertEquals(Kind.DEFORMED_REVENANT, ZombieMiniBosses.roll(SlayerTier.IV, 0.5, 5_000, 0, 0.1));
        assertEquals(Kind.ATONED_CHAMPION, ZombieMiniBosses.roll(SlayerTier.V, 0.5, 5_000, 0, 0.5));
        assertEquals(Kind.ATONED_REVENANT, ZombieMiniBosses.roll(SlayerTier.V, 0.5, 5_000, 0, 0.1));
    }

    @Test
    void needsProgressAPauseAndLuck() {
        assertNull(ZombieMiniBosses.roll(SlayerTier.IV, 0.18, 5_000, 0, 0.5));
        assertNull(ZombieMiniBosses.roll(SlayerTier.IV, 0.5, 900, 0, 0.5));
        assertNull(ZombieMiniBosses.roll(SlayerTier.IV, 0.5, 5_000, 0.2, 0.5));
        assertEquals(Kind.REVENANT_CHAMPION, ZombieMiniBosses.roll(SlayerTier.IV, 0.19, 1_000, 0.19, 0.5));
    }
}
