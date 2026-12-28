package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.List;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;

/**
 * What a Voidgloom Seraph does on each tier. Phase starts are shares of its max health.
 *
 * @param shieldDamageGain damage per second gained for every 3 s the Hitshield stays up
 * @param dissonance       whether the boss damages everyone around it
 * @param glyphStart       health share at which Yang Glyphs begin, 0 for never
 * @param fixationDamage   damage per second of a single Nukekubi Fixation, 0 for a tier without them
 * @param radiationAt      health shares at which Broken Heart Radiation is cast
 */
public record VoidgloomTier(
    int shieldHits,
    double shieldDamageGain,
    boolean dissonance,
    double glyphStart,
    int glyphIntervalTicks,
    double fixationDamage,
    List<Double> radiationAt
) {
    public static final double FIXATION_START = 1D / 3D;
    private static final double DISSONANCE_SHARE = 0.4D;

    public static VoidgloomTier of(SlayerTier tier) {
        return switch (tier) {
            case I -> new VoidgloomTier(15, 0, false, 0, 0, 0, List.of());
            case II -> new VoidgloomTier(30, 0, true, 0.5D, 240, 0, List.of());
            case III -> new VoidgloomTier(60, 2_000, true, 2D / 3D, 160, 600, List.of());
            case IV, V -> new VoidgloomTier(100, 2_000, true, 2D / 3D, 160, 1_500, List.of(5D / 6D, 3D / 6D, 1D / 6D));
        };
    }

    /** All heads together: each one doubles the damage of every other. */
    public double fixationDamage(int heads) {
        return heads <= 0 ? 0 : heads * fixationDamage * Math.pow(2, heads - 1);
    }

    /** The boss's own melee damage, which gives way once its heads out-damage it. */
    public double meleeDamage(double bossDamage, int heads) {
        return fixationDamage(heads) > bossDamage ? 0 : bossDamage;
    }

    public double dissonanceDamage(double bossDamage, int heads) {
        return dissonance ? meleeDamage(bossDamage, heads) * DISSONANCE_SHARE + fixationDamage(heads) : 0;
    }
}
