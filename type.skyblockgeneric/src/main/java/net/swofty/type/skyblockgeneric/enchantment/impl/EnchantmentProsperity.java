package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentProsperity extends StandardEnchantment {
    public EnchantmentProsperity() {
        super(1, new int[]{100, 100, 100, 100, 200}, List.of(EnchantItemGroups.EQUIPMENT),
                new EnchantmentSource(EnchantmentSource.SourceType.FISHING, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * 3 + " <stat:health><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.HEALTH, level * 3);
    }
}
