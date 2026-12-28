package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentPower extends TableEnchantment {
    private static final int[] BONUSES = {8, 16, 24, 32, 40, 50, 65};

    public EnchantmentPower() {
        super(5, CustomCollectionAward.POWER_DISCOUNT, new int[]{10, 20, 30, 40, 50, 100, 200}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 7),
                new EnchantmentSource("Superior Dragon", 7, 7));
    }

    @Override
    public String getDescription(int level) {
        return "Increases bow damage by <a>" + BONUSES[level - 1] + "%<7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, (double) BONUSES[level - 1]).build();
    }
}
