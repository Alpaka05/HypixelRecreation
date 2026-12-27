package net.swofty.type.skyblockgeneric.fishing.lava;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlazingVolcanoTest {
    @ParameterizedTest
    @CsvSource({"-1,false", "6,false", "7,true", "16,true", "17,false"})
    void gusherWindowFollowsAnEruption(int minutesAfter, boolean open) {
        long end = 10_000_000;
        assertEquals(open, BlazingVolcano.isGusherWindow(end, end + Duration.ofMinutes(minutesAfter).toMillis()));
    }

    @Test
    void gusherWindowIsClosedBeforeTheFirstEruption() {
        assertFalse(BlazingVolcano.isGusherWindow(0, Duration.ofMinutes(10).toMillis()));
    }

    @Test
    void eruptionsLastFourToTenMinutes() {
        for (int i = 0; i < 5_000; i++) {
            long minutes = BlazingVolcano.rollEruptionDuration().toMinutes();
            assertTrue(minutes >= 4 && minutes <= 10);
        }
    }

    @ParameterizedTest
    @CsvSource({"0,0", "8,0", "10,0.5", "12,1", "30,1"})
    void goldenFishChanceRisesFromEightToTwelveMinutes(int minutes, double chance) {
        assertEquals(chance, GoldenFishService.spawnChance(Duration.ofMinutes(minutes).toMillis()), 1e-9);
    }
}
