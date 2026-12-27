package net.swofty.type.skyblockgeneric.slayer;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum SlayerTier {
    I(1, "I", "<a>", "Beginner", 0, 2, 1, 40),
    II(2, "II", "<e>", "Strong", 5, 5, 1, 80),
    III(3, "III", "<c>", "Challenging", 10, 8, 1, 120),
    IV(4, "IV", "<4>", "Deadly", 15, 12, 2, 160),
    V(5, "V", "<5>", "Excruciating", 25, 15, 2, 200);

    private final int number;
    private final String numeral;
    /** The colour Hypixel writes a tier's numeral in on the sidebar and on the boss name tag. */
    private final String colourTag;
    private final String difficulty;
    private final int requiredCombatLevel;
    private final int bits;
    /** Permanent Combat Wisdom for the first kill of each boss at this tier. */
    private final int combatWisdom;
    private final int healPerSecond;
}
