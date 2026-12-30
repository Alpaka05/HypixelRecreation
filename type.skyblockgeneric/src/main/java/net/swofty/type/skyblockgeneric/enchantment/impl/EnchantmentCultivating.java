package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentCultivating extends StandardEnchantment implements StackingEnchant {
    private static final int FARMING_FORTUNE_PER_LEVEL = 2;
    private static final long[] REQUIRED_CROPS = {
            0, 1_000, 5_000, 25_000, 100_000, 300_000, 1_500_000, 5_000_000, 20_000_000, 50_000_000
    };

    public EnchantmentCultivating() {
        super(1, new int[]{25, 25, 25, 25, 25, 25, 25, 25, 25, 25}, List.of(EnchantItemGroups.HOE, EnchantItemGroups.AXE),
                new EnchantmentSource(EnchantmentSource.SourceType.COMMUNITY_SHOP, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 1));
    }

    @Override
    public String getDescription(int level) {
        return "Gain <3>+" + level + " <stat:farming_wisdom> <7>and <6>+" + level * FARMING_FORTUNE_PER_LEVEL
                + " <stat:farming_fortune><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withBase(ItemStatistic.FARMING_WISDOM, (double) level)
                .withBase(ItemStatistic.FARMING_FORTUNE, (double) level * FARMING_FORTUNE_PER_LEVEL).build();
    }

    @Override
    public long[] getLevelRequirements() {
        return REQUIRED_CROPS;
    }

    @Override
    public String getProgressDescription(String amount) {
        return "Harvest " + amount + " crops";
    }
}
