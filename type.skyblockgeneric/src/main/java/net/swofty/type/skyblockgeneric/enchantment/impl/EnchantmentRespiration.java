package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentRespiration extends TableEnchantment {
    public EnchantmentRespiration() {
        super(3, null, new int[]{10, 20, 30, 30}, List.of(EnchantItemGroups.HELMET),
                new EnchantmentSource("Nemo's Shop", 4, 4),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 4, 4));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * 15 + " <stat:respiration><7>, which increases the amount of time you can stay under water.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.RESPIRATION, level * 15);
    }
}
