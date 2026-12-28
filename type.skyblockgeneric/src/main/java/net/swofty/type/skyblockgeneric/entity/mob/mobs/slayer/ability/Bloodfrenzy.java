package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

/** Sven Packmaster's Bloodfrenzy stacks and what they strengthen. */
final class Bloodfrenzy {
    private int stacks;

    synchronized void add(int amount) {
        stacks += amount;
    }

    /** Takes half of the stacks away, rounded up, and returns how many that were. */
    synchronized int halve() {
        int removed = (stacks + 1) / 2;
        stacks -= removed;
        return removed;
    }

    synchronized int stacks() {
        return stacks;
    }

    double maulMultiplier() {
        return 1 + 0.5 * stacks();
    }

    double spectrerushMultiplier() {
        return 1 + 0.1 * stacks();
    }

    /** Added to the movement speed attribute: 0.025 for every three stacks. */
    double speedBonus() {
        return stacks() / 3 * 0.025;
    }

    /** Ticks between two Ferocious Charges: 5 s, a quarter second less per stack, at least one second. */
    int chargeIntervalTicks() {
        return Math.max(20, 100 - 5 * stacks());
    }

    double howlRadius() {
        return Math.min(20, 4 + 2 * stacks());
    }
}
