package net.swofty.type.skyblockgeneric.region;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

/**
 * The Blazing Volcano's schedule: every 2 hours plus 0-15 minutes, fixed when the server starts. How long
 * an eruption lasts depends on its explosivity.
 */
public final class VolcanoEruption {
    private static final long MINUTE = 60_000L;
    private static final long STARTED_AT = System.currentTimeMillis();
    private static final long INTERVAL = (120 + ThreadLocalRandom.current().nextInt(16)) * MINUTE;
    private static final long SEED = ThreadLocalRandom.current().nextLong();

    private static final double[] EXPLOSIVITY_CHANCES = {27.12, 23.75, 20.34, 16.95, 6.78, 3.39, 1.69};
    private static final int SHORTEST_MINUTES = 4;

    private VolcanoEruption() {
    }

    public static boolean isErupting(long now) {
        return isErupting(now - STARTED_AT, INTERVAL, SEED);
    }

    /** When the current or latest eruption ends, or 0 if the volcano has not erupted yet. */
    public static long latestEruptionEnd(long now) {
        long end = latestEruptionEnd(now - STARTED_AT, INTERVAL, SEED);
        return end == 0 ? 0 : STARTED_AT + end;
    }

    static boolean isErupting(long uptime, long interval, long seed) {
        return uptime < latestEruptionEnd(uptime, interval, seed);
    }

    static long latestEruptionEnd(long uptime, long interval, long seed) {
        long eruption = uptime / interval;
        if (eruption < 1) return 0;
        double roll = new Random(seed + eruption).nextDouble() * 100;
        return eruption * interval + durationMinutes(roll) * MINUTE;
    }

    static int durationMinutes(double roll) {
        int explosivity = 0;
        while (explosivity < EXPLOSIVITY_CHANCES.length - 1 && roll >= EXPLOSIVITY_CHANCES[explosivity]) {
            roll -= EXPLOSIVITY_CHANCES[explosivity++];
        }
        return SHORTEST_MINUTES + explosivity;
    }
}
