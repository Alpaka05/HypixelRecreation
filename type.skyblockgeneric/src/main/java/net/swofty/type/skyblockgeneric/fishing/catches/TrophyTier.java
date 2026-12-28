package net.swofty.type.skyblockgeneric.fishing.catches;

import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;

public enum TrophyTier {
    BRONZE(NamedTextColor.DARK_GRAY, "Bronze"),
    SILVER(NamedTextColor.GRAY, "Silver"),
    GOLD(NamedTextColor.GOLD, "Gold"),
    DIAMOND(NamedTextColor.AQUA, "Diamond");

    private final TextColor colour;
    private final String displayName;

    TrophyTier(TextColor colour, String displayName) {
        this.colour = colour;
        this.displayName = displayName;
    }

    public TextColor colour() {
        return colour;
    }

    public String displayName() {
        return displayName;
    }
}
