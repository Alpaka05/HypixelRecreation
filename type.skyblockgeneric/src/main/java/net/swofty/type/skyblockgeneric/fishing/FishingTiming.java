package net.swofty.type.skyblockgeneric.fishing;

import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingTiming {
    private static final int TICKS_PER_SECOND = 20;
    private static final double SPEED_SCALE = 7.181;
    private static final double AVERAGE_COUNTDOWN_SECONDS = 2.5;
    private static final int MIN_COUNTDOWN_TICKS = 20;
    private static final int MAX_COUNTDOWN_TICKS = 80;

    public static int approachTicks(double fishingSpeed, double speedCap, int lureLevel, RandomGenerator random) {
        double multiplier = random.nextDouble() * (1 - lureLevel * 0.05) / 0.7 + 0.5;
        return (int) Math.round(averageApproachSeconds(fishingSpeed, speedCap) * multiplier * TICKS_PER_SECOND);
    }

    static double averageApproachSeconds(double fishingSpeed, double speedCap) {
        if (fishingSpeed >= speedCap) return 0;
        double speed = Math.max(0, fishingSpeed) * SPEED_SCALE / speedCap;
        double catchRate = speed * speed * speed / 3 + 17 * speed * speed / 2 + 433 * speed / 6 + 360;
        return Math.max(0, 3600 / catchRate - AVERAGE_COUNTDOWN_SECONDS);
    }

    public static int countdownTicks(int quickBiteLevel, RandomGenerator random) {
        int ticks = random.nextInt(MIN_COUNTDOWN_TICKS, MAX_COUNTDOWN_TICKS + 1);
        return (int) Math.round(ticks * (1 - quickBiteLevel * 0.05));
    }

    public static boolean attractsInstantly(double chancePercent, RandomGenerator random) {
        return random.nextDouble() * 100 < chancePercent;
    }
}
