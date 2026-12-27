package net.swofty.type.skyblockgeneric.region.mining;

public final class MiningFormulas {
    private static final int SOFT_CAP_TICKS = 4;

    private MiningFormulas() {
    }

    /**
     * Speeds above the instant threshold bypass the soft cap; plain blocks need 30x their strength, everything else 60x.
     */
    public static int breakTicks(double strength, double miningSpeed, boolean plainBlock) {
        if (miningSpeed > strength * (plainBlock ? 30 : 60)) return 1;
        return (int) Math.max(SOFT_CAP_TICKS, Math.round(strength * 30 / Math.max(miningSpeed, 1)));
    }

    /**
     * Every full 100 is guaranteed, the remainder is the chance of one more.
     */
    public static int rollPercentage(double percentage, double roll) {
        if (percentage <= 0) return 0;
        int guaranteed = (int) (percentage / 100);
        return roll * 100 < percentage - guaranteed * 100D ? guaranteed + 1 : guaranteed;
    }
}
