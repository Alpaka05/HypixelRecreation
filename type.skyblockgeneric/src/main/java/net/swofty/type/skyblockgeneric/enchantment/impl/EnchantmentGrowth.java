package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentGrowth extends TableEnchantment {
    private static final int HEALTH_PER_LEVEL = 15;

    public EnchantmentGrowth() {
        super(5, CustomCollectionAward.GROWTH_DISCOUNT, new int[]{10, 20, 30, 40, 50, 100, 200}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource(EnchantmentSource.SourceType.DARK_AUCTION, 6, 6),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 7));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * HEALTH_PER_LEVEL + " <stat:health><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.HEALTH, level * HEALTH_PER_LEVEL);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 5;
    }
}
