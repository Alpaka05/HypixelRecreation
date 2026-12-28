package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentPower extends ExperimentRewardEnchantment {
    private static final double[] BONUSES = {8, 16, 24, 32, 40, 50, 65};

    public EnchantmentPower() {
        super("", EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Increases bow damage by <a>" + (int) BONUSES[level - 1] + "%<7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, BONUSES[level - 1]).build();
    }
}
