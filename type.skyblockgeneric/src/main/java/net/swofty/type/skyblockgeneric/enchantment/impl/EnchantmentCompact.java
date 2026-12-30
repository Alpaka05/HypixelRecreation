package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentCompact extends StandardEnchantment implements StackingEnchant {
    private static final double[] ENCHANTED_ITEM_CHANCE = {0.25, 0.27, 0.29, 0.31, 0.33, 0.36, 0.4, 0.44, 0.5, 0.57};
    private static final long[] REQUIRED_BLOCKS = {0, 100, 500, 1_500, 5_000, 15_000, 50_000, 150_000, 500_000, 1_000_000};

    public EnchantmentCompact() {
        super(1, new int[]{25, 25, 25, 25, 25, 25, 25, 25, 25, 25},
                List.of(EnchantItemGroups.PICKAXE, EnchantItemGroups.DRILL, EnchantItemGroups.GAUNTLET),
                new EnchantmentSource(EnchantmentSource.SourceType.COMMUNITY_SHOP, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 1));
    }

    @Override
    public String getDescription(int level) {
        return "Gain <3>+" + level + " <stat:mining_wisdom> <7>and a <a>" + format(enchantedItemChance(level))
                + "% <7>chance to drop an enchanted item.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.MINING_WISDOM, level);
    }

    /** In percent, for every block that is mined. */
    public static double enchantedItemChance(int level) {
        return ENCHANTED_ITEM_CHANCE[level - 1];
    }

    @Override
    public long[] getLevelRequirements() {
        return REQUIRED_BLOCKS;
    }

    @Override
    public String getProgressDescription(String amount) {
        return "Break " + amount + " blocks";
    }
}
