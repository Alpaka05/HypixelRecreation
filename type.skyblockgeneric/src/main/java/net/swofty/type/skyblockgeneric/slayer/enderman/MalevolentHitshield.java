package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.swofty.commons.text.Text;

/**
 * The Voidgloom Seraph's Malevolent Hitshield: up on spawn and again at 2/3 and 1/3 health, and taken down
 * by a number of hits, whatever their damage.
 */
public final class MalevolentHitshield {
    private static final double TOLERANCE = 1e-6;

    private final int hits;
    private final Deque<Double> thresholds = new ArrayDeque<>(List.of(2D / 3D, 1D / 3D));
    private int hitsLeft;

    public MalevolentHitshield(int hits) {
        this.hits = hits;
        this.hitsLeft = hits;
    }

    public synchronized boolean isUp() {
        return hitsLeft > 0;
    }

    /**
     * The damage that reaches the boss. A shield that is up takes the hit; otherwise the hit stops at the
     * health where the next shield comes up, so no single hit skips a phase.
     */
    public synchronized float filter(double health, double maxHealth, float damage) {
        if (hitsLeft > 0) {
            hitsLeft--;
            return 0F;
        }
        if (thresholds.isEmpty()) {
            return damage;
        }
        double untilShield = health - thresholds.getFirst() * maxHealth;
        return untilShield <= maxHealth * TOLERANCE ? 0F : (float) Math.min(damage, untilShield);
    }

    /** Puts the next shield up if the boss is low enough for it. */
    public synchronized boolean raiseIfDue(double health, double maxHealth) {
        if (hitsLeft > 0 || !reached(health, maxHealth)) {
            return false;
        }
        thresholds.removeFirst();
        hitsLeft = hits;
        return true;
    }

    /** Replaces the health on the boss's name tag. SkyHanni reads {@code <colour><bold>94 Hits}. */
    public synchronized Text line() {
        String colour = hitsLeft * 2 > hits ? "<f>" : "<c>";
        return Text.of(colour + "<l>{} {}", hitsLeft, hitsLeft == 1 ? "Hit" : "Hits");
    }

    private boolean reached(double health, double maxHealth) {
        return !thresholds.isEmpty() && health <= (thresholds.getFirst() + TOLERANCE) * maxHealth;
    }
}
