package net.swofty.type.skyblockgeneric.slayer.blaze;

import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class InfernoMiniBossesTest {
    @Test
    void needsTierProgressTimeAndLuck() {
        assertNull(InfernoMiniBosses.roll(2, 1, 5_000, 0.2, 0, 0));
        assertNull(InfernoMiniBosses.roll(3, 0.18, 5_000, 0.2, 0, 0));
        assertNull(InfernoMiniBosses.roll(3, 0.19, 999, 0.2, 0, 0));
        assertNull(InfernoMiniBosses.roll(3, 0.19, 1_000, 0.2, 0.2, 0));
        assertEquals(Kind.FLARE_DEMON, InfernoMiniBosses.roll(3, 0.19, 1_000, 0.2, 0.19, 0));
        assertEquals(Kind.FLARE_DEMON, InfernoMiniBosses.roll(3, 0.19, 1_000, 0.3, 0.29, 0));
    }

    @Test
    void oneInFiveOnTierFourIsTheStrongerDemon() {
        assertEquals(Kind.BURNINGSOUL_DEMON, InfernoMiniBosses.roll(4, 0.5, 1_000, 0.2, 0, 0.19));
        assertEquals(Kind.KINDLEHEART_DEMON, InfernoMiniBosses.roll(4, 0.5, 1_000, 0.2, 0, 0.2));
    }
}
