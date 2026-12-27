package net.swofty.type.skyblockgeneric.user;

import lombok.RequiredArgsConstructor;

import java.util.function.LongSupplier;

/** The Vitality healing items are paid with. It refills by 5% of its maximum per second. */
@RequiredArgsConstructor
public final class VitalityPool {
    private static final double REGENERATION_PER_SECOND = 0.05D;

    private final LongSupplier clock;
    private double missing;
    private long updatedAt;
    private boolean used;

    public synchronized double available(double maximum) {
        long now = clock.getAsLong();
        double regenerated = maximum * REGENERATION_PER_SECOND * (now - updatedAt) / 1000D;
        missing = Math.clamp(missing - regenerated, 0D, maximum);
        updatedAt = now;
        return maximum - missing;
    }

    public synchronized boolean spend(double maximum, double amount) {
        if (available(maximum) < amount) {
            return false;
        }
        missing += amount;
        used = true;
        return true;
    }

    /** Hypixel shows Vitality on the action bar only once a healing item has been used. */
    public synchronized boolean hasBeenUsed() {
        return used;
    }
}
