package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

/**
 * The Magma Boss' "Damage Soaked" meter for one cycle. It has to fill once before the boss splits and can
 * fill twice more; the more it soaks up, the more the boss' damage grows.
 */
final class MagmaSoakMeter {
    static final double FILL_DAMAGE = 32_000_000;
    static final int BAR_LENGTH = 25;
    private static final int[] BONUS_PER_FILL = {0, 20, 25, 35};
    private static final String[] FILL_COLOURS = {"<7>", "<e>", "<6>", "<c>"};
    private static final int MAX_FILLS = BONUS_PER_FILL.length - 1;

    private double soaked;

    /** Takes a hit and returns how much of it the meter still had room for. */
    synchronized double absorb(double damage) {
        double accepted = Math.max(0, Math.min(damage, FILL_DAMAGE * MAX_FILLS - soaked));
        soaked += accepted;
        return accepted;
    }

    synchronized double soaked() {
        return soaked;
    }

    synchronized int fills() {
        return (int) (soaked / FILL_DAMAGE);
    }

    int bonusPercent() {
        return BONUS_PER_FILL[fills()];
    }

    /** 25 ticks: the fill in progress drawn over the colour of the last full one. */
    synchronized String bar() {
        int fills = fills();
        if (fills == MAX_FILLS) return bar(FILL_COLOURS[MAX_FILLS], "", BAR_LENGTH, "▎");
        double progress = soaked / FILL_DAMAGE - fills;
        return bar(FILL_COLOURS[fills + 1], FILL_COLOURS[fills], (int) (progress * BAR_LENGTH), "▎");
    }

    static String bar(String filledColour, String emptyColour, int filled, String symbol) {
        int clamped = Math.clamp(filled, 0, BAR_LENGTH);
        return filledColour + symbol.repeat(clamped) + emptyColour + symbol.repeat(BAR_LENGTH - clamped);
    }
}
