package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentIceCold extends StandardEnchantment {
    public EnchantmentIceCold() {
        super(1, new int[]{27, 41, 55, 68, 82}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource("Frozen Corpses", 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level + " <stat:cold_resistance><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.COLD_RESISTANCE, level);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 30;
    }
}
