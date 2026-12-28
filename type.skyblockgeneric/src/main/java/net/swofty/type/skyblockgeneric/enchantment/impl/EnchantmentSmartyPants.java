package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentSmartyPants extends StandardEnchantment {
    public EnchantmentSmartyPants() {
        super(1, new int[]{20, 40, 60, 80, 100}, List.of(EnchantItemGroups.LEGGINGS),
                new EnchantmentSource("Voidgloom Seraph", 1, 5),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * 5 + " <stat:intelligence><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.INTELLIGENCE, level * 5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 21;
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 5;
    }
}
