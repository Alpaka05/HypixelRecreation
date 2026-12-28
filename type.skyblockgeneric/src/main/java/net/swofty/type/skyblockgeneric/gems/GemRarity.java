package net.swofty.type.skyblockgeneric.gems;

import lombok.Getter;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.swofty.commons.skyblock.item.Rarity;

import java.util.List;

@Getter
public enum GemRarity {
    ROUGH("Rough", Rarity.COMMON, 1, NamedTextColor.WHITE),
    FLAWED("Flawed", Rarity.UNCOMMON, 100, NamedTextColor.GREEN, "<7>A slightly better version of {GEM}<7>,", "<7>but it could still use some work."),
    FINE("Fine", Rarity.RARE, 10000, NamedTextColor.BLUE, "<7>A type of {GEM} <7>that has clearly", "<7>been treated with care."),
    FLAWLESS("Flawless", Rarity.EPIC, 100000, NamedTextColor.DARK_PURPLE, "<7>A near perfect version of {GEM}<7>."),
    PERFECT("Perfect", Rarity.LEGENDARY, 500000, NamedTextColor.GOLD, "<7>A perfectly refined {GEM}<7>."),
    ;

    /** Every quality is crafted from this many gemstones of the quality below it. */
    private static final int GEMS_PER_QUALITY = 80;

    public final String name;
    public final Rarity rarity;
    public final Integer costToRemove;
    public final List<String> description;
    public final TextColor bracketColor;

    GemRarity(String name, Rarity rarity, Integer costToRemove, TextColor bracketColor, String... description) {
        this.name = name;
        this.rarity = rarity;
        this.costToRemove = costToRemove;
        this.bracketColor = bracketColor;
        this.description = List.of(description);
    }

    public int getRoughEquivalent() {
        return switch (this) {
            case ROUGH -> 1;
            case FLAWED -> GEMS_PER_QUALITY;
            case FINE -> GEMS_PER_QUALITY * GEMS_PER_QUALITY;
            case FLAWLESS -> GEMS_PER_QUALITY * GEMS_PER_QUALITY * GEMS_PER_QUALITY;
            case PERFECT -> 5 * GEMS_PER_QUALITY * GEMS_PER_QUALITY * GEMS_PER_QUALITY;
        };
    }
}
