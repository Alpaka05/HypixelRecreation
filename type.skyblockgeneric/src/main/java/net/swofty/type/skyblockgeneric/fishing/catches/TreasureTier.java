package net.swofty.type.skyblockgeneric.fishing.catches;

import java.util.random.RandomGenerator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;

@Getter
@RequiredArgsConstructor
public enum TreasureTier {
    GOOD(NamedTextColor.GOLD),
    GREAT(NamedTextColor.GOLD),
    OUTSTANDING(NamedTextColor.LIGHT_PURPLE);

    private static final double GREAT_CHANCE = 10;
    private static final double OUTSTANDING_CHANCE = 1;

    private final NamedTextColor colour;

    public static TreasureTier roll(double qualityBonusPercent, RandomGenerator random) {
        double multiplier = 1 + qualityBonusPercent / 100;
        double roll = random.nextDouble() * 100;
        if (roll < OUTSTANDING_CHANCE * multiplier) return OUTSTANDING;
        if (roll < (OUTSTANDING_CHANCE + GREAT_CHANCE) * multiplier) return GREAT;
        return GOOD;
    }
}
