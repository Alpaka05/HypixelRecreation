package net.swofty.type.skyblockgeneric.slayer.enderman;

/** Splits every hit into four equal parts: one right away and one in each of the next three seconds. */
final class DelayedDamage {
    private static final int SECONDS = 3;

    private float pending;
    private int secondsLeft;

    /** Takes a hit and returns the part of it that lands now. Whatever is still pending starts over. */
    synchronized float absorb(float damage) {
        float now = damage / (SECONDS + 1);
        pending += damage - now;
        secondsLeft = SECONDS;
        return now;
    }

    /** The damage due this second. */
    synchronized float release() {
        if (secondsLeft == 0) {
            return 0;
        }
        float due = pending / secondsLeft--;
        pending -= due;
        return due;
    }

    synchronized boolean isEmpty() {
        return secondsLeft == 0;
    }

    synchronized void clear() {
        pending = 0;
        secondsLeft = 0;
    }
}
