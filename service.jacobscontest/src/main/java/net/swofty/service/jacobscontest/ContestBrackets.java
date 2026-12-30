package net.swofty.service.jacobscontest;

import java.util.List;

public final class ContestBrackets {
    private static final List<String> BEST_FIRST = List.of("DIAMOND", "PLATINUM", "GOLD", "SILVER", "BRONZE");
    private static final JacobsContestConfig CONFIG = JacobsContestConfig.load();

    private ContestBrackets() {
    }

    public static String bracket(ContestScoreDatabase.Standing standing) {
        return bracket(CONFIG, standing);
    }

    /** The first player behind the cutoff still belongs to the bracket. Empty for everyone who reached none. */
    static String bracket(JacobsContestConfig config, ContestScoreDatabase.Standing standing) {
        for (String bracket : BEST_FIRST) {
            long cutoff = standing.participants() * config.getTopPercent(bracket, standing.goated()) / 100;
            if (standing.position() <= cutoff + 1) return bracket;
        }
        return "";
    }
}
