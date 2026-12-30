package net.swofty.type.skyblockgeneric.trapper;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.StringUtility;

import java.util.random.RandomGenerator;

@Getter
@RequiredArgsConstructor
public enum AnimalRarity {
    TRACKABLE("<f>", 240, 100, 2, 1, 50, 100, 1 / 50_000D),
    UNTRACKABLE("<a>", 180, 500, 4, 10, 100, 130, 1 / 25_000D),
    UNDETECTED("<9>", 120, 1_000, 6, 100, 250, 160, 1 / 10_000D),
    ENDANGERED("<5>", 60, 5_000, 8, 1_000, 500, 200, 1 / 5_000D),
    ELUSIVE("<6>", 6, 10_000, 16, 10_000, 3_000, 250, 1 / 2_500D);

    private static final int TOTAL_WEIGHT = 606;

    private final String color;
    private final int weight;
    private final double health;
    private final int pelts;
    private final int coins;
    private final int huntingExperience;
    /** Hypixel only says that rarer animals run faster, the figures are not known. */
    private final double speed;
    private final double peltDyeChance;

    public static AnimalRarity roll(RandomGenerator random) {
        int left = random.nextInt(TOTAL_WEIGHT);
        for (AnimalRarity rarity : values()) {
            left -= rarity.weight;
            if (left < 0) return rarity;
        }
        throw new IllegalStateException("The weights do not add up to " + TOTAL_WEIGHT);
    }

    public int getLevel() {
        return ordinal() + 1;
    }

    public String getDisplayName() {
        return StringUtility.toNormalCase(name());
    }

    public boolean flees() {
        return this != TRACKABLE;
    }

    public boolean blinds() {
        return this == ENDANGERED || this == ELUSIVE;
    }
}
