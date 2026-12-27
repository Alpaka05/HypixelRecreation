package net.swofty.type.dwarvenmines.event;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GoblinRaidTest {

    @ParameterizedTest
    @CsvSource({"25, true, 22500", "24, true, 3200", "25, false, 11250", "24, false, 1200"})
    void rewardsPersonalKillsAndTheMilestone(int kills, boolean won, int powder) {
        assertEquals(powder, GoblinRaid.powderReward(kills, won));
    }
}
