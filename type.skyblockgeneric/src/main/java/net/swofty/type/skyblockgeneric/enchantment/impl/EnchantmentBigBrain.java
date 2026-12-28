package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentBigBrain extends StandardEnchantment {
    public EnchantmentBigBrain() {
        super(3, new int[]{60, 80, 100}, List.of(EnchantItemGroups.HELMET),
                new EnchantmentSource("Voidgloom Seraph", 3, 5),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 3, 5));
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
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.SMALL_BRAIN);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 21;
    }
}
