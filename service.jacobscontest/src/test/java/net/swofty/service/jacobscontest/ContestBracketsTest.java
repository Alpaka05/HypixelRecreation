package net.swofty.service.jacobscontest;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ContestBracketsTest {
    private static final JacobsContestConfig CONFIG = JacobsContestConfig.load(Path.of("../configuration/skyblock/garden/jacobs_contests.yml"));

    private static String bracket(long position, long participants, boolean goated) {
        return ContestBrackets.bracket(CONFIG, new ContestScoreDatabase.Standing(position, participants, goated));
    }

    @Test
    void everyBracketEndsOnePlaceBehindItsCutoff() {
        assertEquals("DIAMOND", bracket(21, 1_000, false));
        assertEquals("PLATINUM", bracket(22, 1_000, false));
        assertEquals("PLATINUM", bracket(51, 1_000, false));
        assertEquals("GOLD", bracket(101, 1_000, false));
        assertEquals("SILVER", bracket(301, 1_000, false));
        assertEquals("BRONZE", bracket(601, 1_000, false));
        assertEquals("", bracket(602, 1_000, false));
    }

    @Test
    void finneganLetsMorePlayersIn() {
        assertEquals("DIAMOND", bracket(51, 1_000, true));
        assertEquals("BRONZE", bracket(701, 1_000, true));
    }

    @Test
    void theOnlyParticipantWins() {
        assertEquals("DIAMOND", bracket(1, 1, false));
    }
}
