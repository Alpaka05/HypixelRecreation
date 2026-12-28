package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentFeatherFalling extends TableEnchantment {
    public static final int PERCENT_PER_LEVEL = 5;

    public EnchantmentFeatherFalling() {
        super(5, CustomCollectionAward.FEATHER_FALLING_DISCOUNT, new int[]{10, 15, 20, 25, 30, 60, 80, 100, 120, 140}, List.of(EnchantItemGroups.BOOTS),
                new EnchantmentSource(EnchantmentSource.SourceType.CATACOMBS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 10));
    }

    @Override
    public String getDescription(int level) {
        return "Increases how high you can fall before taking fall damage by <a>" + level + " <7>and reduces fall damage by <a>" + level * PERCENT_PER_LEVEL + "%<7>.";
    }
}
