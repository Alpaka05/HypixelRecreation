package net.swofty.type.crimsonisle.dojo.tests;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DojoScoringTest {
    @Test
    void masteryTargetsGainValueWithAge() {
        assertEquals(8, MasterySession.pointsAt(0));
        assertEquals(16, MasterySession.pointsAt(50));
        assertEquals(32, MasterySession.pointsAt(MasterySession.TARGET_LIFETIME_TICKS - 1));
    }

    @Test
    void controlAccuracyDropsWithDistanceFromTheSkeleton() {
        Pos eyes = new Pos(0, 0, 0);
        Vec forward = new Vec(0, 0, 1);

        assertEquals(1, ControlSession.accuracy(eyes, forward, new Pos(0.4, 0, 10)));
        assertEquals(0.5, ControlSession.accuracy(eyes, forward, new Pos(1.25, 0, 10)), 0.001);
        assertEquals(0, ControlSession.accuracy(eyes, forward, new Pos(3, 0, 10)));
        assertEquals(0, ControlSession.accuracy(eyes, forward, new Pos(0, 0, -10)));
    }

    @Test
    void swiftnessJumpsGrowWithTheScore() {
        for (int attempt = 0; attempt < 200; attempt++) {
            assertEquals(1, SwiftnessSession.jumpDistance(470));
            assertTrue(SwiftnessSession.jumpDistance(480) <= 2);
            assertTrue(SwiftnessSession.jumpDistance(850) <= 3);
        }
    }

    @Test
    void staminaWallsOnlyOpenAtTheHole() {
        StaminaSession.Wall wall = new StaminaSession.Wall(true, false, -2, 3);

        assertTrue(wall.isHole(-2, 1));
        assertTrue(wall.isHole(0, 2));
        assertFalse(wall.isHole(1, 1));
        assertFalse(wall.isHole(0, 3));
        assertEquals(StaminaSession.Difficulty.EASY, StaminaSession.Difficulty.of(0));
        assertEquals(StaminaSession.Difficulty.INSANE, StaminaSession.Difficulty.of(200 * 20));
    }
}
