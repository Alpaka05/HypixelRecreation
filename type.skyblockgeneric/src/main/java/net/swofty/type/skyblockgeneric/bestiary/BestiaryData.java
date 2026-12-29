package net.swofty.type.skyblockgeneric.bestiary;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.random.RandomGenerator;

/** What the tiers of a family give against its mobs. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BestiaryData {
    private static final int STATISTIC_PER_TIER = 3;
    private static final double FARMING_FORTUNE_PER_TIER = 0.4;
    private static final int COIN_PERCENTAGE_PER_TIER = 2;
    private static final int EXTRA_ORB_CHANCE_PER_TIER = 50;

    public static int magicFind(int tiers) {
        return STATISTIC_PER_TIER * tiers;
    }

    public static int strength(int tiers) {
        return STATISTIC_PER_TIER * tiers;
    }

    /** What the tiers of a pest family give instead of Magic Find and Strength, everywhere. */
    public static double farmingFortune(int tiers) {
        return FARMING_FORTUNE_PER_TIER * tiers;
    }

    public static int coinPercentage(int tiers) {
        return COIN_PERCENTAGE_PER_TIER * tiers;
    }

    /** Every full 100% is a guaranteed extra XP orb. */
    public static int extraOrbChance(int tiers) {
        return EXTRA_ORB_CHANCE_PER_TIER * tiers;
    }

    public static int rollExtraOrbs(int tiers, RandomGenerator random) {
        int chance = extraOrbChance(tiers);
        return chance / 100 + (random.nextInt(100) < chance % 100 ? 1 : 0);
    }
}
