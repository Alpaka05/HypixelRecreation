package net.swofty.dungeons.catacombs;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Experience table shared by the Catacombs level and the five class levels. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatacombsLevels {
    public static final int MAX_LEVEL = 50;

    private static final long[] REQUIRED = {
            50, 75, 110, 160, 230, 330, 470, 670, 950, 1_340,
            1_890, 2_665, 3_760, 5_260, 7_380, 10_300, 14_400, 20_000, 27_600, 38_000,
            52_500, 71_500, 97_000, 132_000, 180_000, 243_000, 328_000, 445_000, 600_000, 800_000,
            1_065_000, 1_410_000, 1_900_000, 2_500_000, 3_300_000, 4_300_000, 5_600_000, 7_200_000, 9_200_000, 12_000_000,
            15_000_000, 19_000_000, 24_000_000, 30_000_000, 38_000_000, 48_000_000, 60_000_000, 75_000_000, 93_000_000, 116_250_000
    };

    private static final int[] STAT_BOOSTS = {10, 15, 20, 25, 31, 38, 46, 55};
    private static final int LATER_STAT_BOOST = 10;

    /** By how many percent a Catacombs level raises the statistics of Dungeon items inside The Catacombs. */
    public static int statBoost(int level) {
        int last = STAT_BOOSTS.length - 1;
        return level <= last ? STAT_BOOSTS[level] : STAT_BOOSTS[last] + (level - last) * LATER_STAT_BOOST;
    }

    public static int level(double experience) {
        double remaining = experience;
        int level = 0;
        while (level < MAX_LEVEL && remaining >= REQUIRED[level]) {
            remaining -= REQUIRED[level];
            level++;
        }
        return level;
    }

    public static double progress(double experience) {
        double remaining = experience;
        for (int level = 0; level < level(experience); level++) {
            remaining -= REQUIRED[level];
        }
        return remaining;
    }

    /** Experience needed to go from {@code level} to the next one, or 0 at the cap. */
    public static long required(int level) {
        return level >= MAX_LEVEL ? 0 : REQUIRED[level];
    }
}
