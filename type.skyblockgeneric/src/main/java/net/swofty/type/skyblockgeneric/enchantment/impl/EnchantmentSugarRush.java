package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentSugarRush extends StandardEnchantment {
    public EnchantmentSugarRush() {
        super(1, new int[]{20, 25, 30}, List.of(EnchantItemGroups.BOOTS),
                new EnchantmentSource("Spooky Festival", 1, 3),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 3));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * 2 + " <stat:speed><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.SPEED, level * 2);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 7;
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }
}
