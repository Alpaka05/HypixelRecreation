package net.swofty.type.skyblockgeneric.event.actions.custom;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ActionVanquisherSpawnTest {
    @ParameterizedTest
    @CsvSource({"1,640", "640,640", "641,320", "749,320", "750,1", "900,1"})
    void chanceDoublesAfter640KillsAndIsCertainAt750(int kills, int oneIn) {
        assertEquals(1D / oneIn, ActionVanquisherSpawn.spawnChance(kills));
    }
}
