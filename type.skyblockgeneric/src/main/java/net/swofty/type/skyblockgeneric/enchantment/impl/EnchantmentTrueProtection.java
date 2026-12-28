package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentTrueProtection extends StandardEnchantment {
    public EnchantmentTrueProtection() {
        super(1, new int[]{40}, List.of(EnchantItemGroups.CHESTPLATE),
                new EnchantmentSource("Old Shaman Nyko", 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 1));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+5 <stat:true_defense><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.TRUE_DEFENSE, 5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 15;
    }
}
