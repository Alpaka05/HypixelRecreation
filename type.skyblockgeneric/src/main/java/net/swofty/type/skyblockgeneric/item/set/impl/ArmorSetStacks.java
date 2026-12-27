package net.swofty.type.skyblockgeneric.item.set.impl;

/** Stacks that are gained at most once per cooldown and drain one by one while none is gained. */
public final class ArmorSetStacks {
    private int stacks;
    private long lastGain = Long.MIN_VALUE;
    private long drainedUntil;

    public synchronized boolean gain(long now, long cooldownMs, long drainMs, int maximum) {
        int current = current(now, drainMs);
        if (lastGain != Long.MIN_VALUE && now - lastGain < cooldownMs) return false;
        stacks = Math.min(maximum, current + 1);
        lastGain = now;
        drainedUntil = now;
        return true;
    }

    public synchronized int current(long now, long drainMs) {
        long drained = Math.max(0, (now - drainedUntil) / drainMs);
        if (stacks > 0 && drained > 0) {
            stacks = (int) Math.max(0, stacks - drained);
            drainedUntil += drained * drainMs;
        }
        return stacks;
    }

    public synchronized boolean consume(int amount, long now, long drainMs) {
        if (current(now, drainMs) < amount) return false;
        stacks -= amount;
        return true;
    }
}
