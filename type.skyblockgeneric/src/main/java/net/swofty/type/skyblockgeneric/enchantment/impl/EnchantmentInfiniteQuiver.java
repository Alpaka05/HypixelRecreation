package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EnchantmentInfiniteQuiver extends TableEnchantment {
    private static final int PERCENT_PER_LEVEL = 3;

    public EnchantmentInfiniteQuiver() {
        super(5, CustomCollectionAward.INFINITE_QUIVER_DISCOUNT, new int[]{10, 15, 20, 25, 30, 60, 80, 100, 120, 140}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.CATACOMBS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 10));
    }

    @Override
    public String getDescription(int level) {
        return "Saves arrows <a>" + level * PERCENT_PER_LEVEL + "% <7>of the time when you fire your bow.";
    }

    public static boolean savesArrow(int level) {
        return ThreadLocalRandom.current().nextInt(100) < level * PERCENT_PER_LEVEL;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 2;
    }
}
