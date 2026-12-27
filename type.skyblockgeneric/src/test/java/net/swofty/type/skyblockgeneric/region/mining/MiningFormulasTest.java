package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.block.BlockFace;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MiningFormulasTest {

    @ParameterizedTest
    @CsvSource({
            "500, 225, false, 67",     // gray wool with a Fractured Mithril Pickaxe
            "2000, 100, false, 600",   // titanium with a Rusty Titanium Pickaxe
            "500, 3334, false, 4",     // reaching the soft cap
            "500, 30000, false, 4",    // the soft cap holds up to the instant threshold
            "500, 30001, false, 1",
            "15, 450, true, 4",
            "15, 451, true, 1",
            "30, 0, false, 900"
    })
    void followsTheBlockStrengthTable(double strength, double speed, boolean plainBlock, int ticks) {
        assertEquals(ticks, MiningFormulas.breakTicks(strength, speed, plainBlock));
    }

    @ParameterizedTest
    @CsvSource({"0, 0, 0", "99, 0.98, 1", "99, 0.99, 0", "100, 0, 1", "250, 0.49, 3", "250, 0.5, 2", "-10, 0, 0"})
    void guaranteesEveryFullHundredAndRollsTheRest(double percentage, double roll, int expected) {
        assertEquals(expected, MiningFormulas.rollPercentage(percentage, roll));
    }

    @Test
    void precisionMiningOnlyCountsWhenLookingAtTheTarget() {
        Vec eye = new Vec(0, 1.6, 0);
        Vec target = new Vec(0, 1.6, 3);

        assertTrue(PrecisionTarget.isAimedAt(eye, new Vec(0, 0, 1), target));
        assertFalse(PrecisionTarget.isAimedAt(eye, new Vec(0.2, 0, 1).normalize(), target));
        assertFalse(PrecisionTarget.isAimedAt(eye, new Vec(0, 0, -1), target));
        assertEquals(BlockFace.NORTH, PrecisionTarget.facing(new Vec(0.2, 0.4, -3)));
        assertEquals(BlockFace.TOP, PrecisionTarget.facing(new Vec(0.2, 2, -1)));
    }
}
