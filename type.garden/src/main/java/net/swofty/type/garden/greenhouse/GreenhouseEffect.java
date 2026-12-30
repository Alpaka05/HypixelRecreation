package net.swofty.type.garden.greenhouse;

import lombok.RequiredArgsConstructor;

import java.util.EnumSet;
import java.util.Set;

/** What a plant does to the plants around it. */
@RequiredArgsConstructor
public enum GreenhouseEffect {
    HARVEST_BOOST(true),
    IMPROVED_HARVEST_BOOST(true),
    XP_BOOST(true),
    IMPROVED_XP_BOOST(true),
    WATER_RETAIN(true),
    IMPROVED_WATER_RETAIN(true),
    IMMUNITY(true),
    BONUS_DROPS(true),
    EFFECT_SPREAD(true),
    HARVEST_LOSS(false),
    XP_LOSS(false),
    WATER_DRAIN(false);

    private final boolean positive;

    static Set<GreenhouseEffect> withoutNegative(Set<GreenhouseEffect> effects) {
        Set<GreenhouseEffect> positive = EnumSet.noneOf(GreenhouseEffect.class);
        effects.stream().filter(effect -> effect.positive).forEach(positive::add);
        return positive;
    }

    /** Every positive kind once, the normal and the improved strength count as the same. */
    static boolean coversAllPositive(Set<GreenhouseEffect> effects) {
        return (effects.contains(HARVEST_BOOST) || effects.contains(IMPROVED_HARVEST_BOOST))
                && (effects.contains(XP_BOOST) || effects.contains(IMPROVED_XP_BOOST))
                && (effects.contains(WATER_RETAIN) || effects.contains(IMPROVED_WATER_RETAIN))
                && effects.contains(IMMUNITY) && effects.contains(BONUS_DROPS) && effects.contains(EFFECT_SPREAD);
    }

    static double yieldBonus(Set<GreenhouseEffect> effects) {
        double bonus = effects.contains(IMPROVED_HARVEST_BOOST) ? 0.3 : effects.contains(HARVEST_BOOST) ? 0.2 : 0;
        return effects.contains(HARVEST_LOSS) ? bonus - 0.2 : bonus;
    }

    static double waterRetention(Set<GreenhouseEffect> effects) {
        double retention = effects.contains(IMPROVED_WATER_RETAIN) ? 2 : effects.contains(WATER_RETAIN) ? 1.5 : 1;
        return effects.contains(WATER_DRAIN) ? retention - 0.3 : retention;
    }
}
