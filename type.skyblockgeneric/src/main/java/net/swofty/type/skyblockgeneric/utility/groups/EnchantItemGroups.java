package net.swofty.type.skyblockgeneric.utility.groups;

import lombok.Getter;
import net.swofty.commons.StringUtility;

import java.util.List;

@Getter
public enum EnchantItemGroups {
    TOOLS("Tools"),
    PICKAXE("Pickaxe"),
    SWORD("Sword"),
    FISHING_WEAPON("Sword"),
    LONG_SWORD("Longsword"),
    ARMOR("Armor"),
    FISHING_ROD("Fishing Rod"),
    GAUNTLET("Gauntlet"),
    DRILL("Drill"),
    BOW("Bow"),
    HOE("Hoe"),
    AXE("Axe"),
    HELMET("Helmet"),
    CHESTPLATE("Chestplate"),
    LEGGINGS("Leggings"),
    BOOTS("Boots"),
    EQUIPMENT("Equipment"),
    NECKLACE("Necklace"),
    ;

    public static final List<EnchantItemGroups> MELEE_WEAPONS = List.of(SWORD, FISHING_WEAPON, LONG_SWORD, GAUNTLET);

    private final String displayName;

    EnchantItemGroups(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return StringUtility.toNormalCase(super.toString().toLowerCase());
    }
}
