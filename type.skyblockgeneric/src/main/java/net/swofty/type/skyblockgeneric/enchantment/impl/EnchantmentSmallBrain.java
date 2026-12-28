package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentSmallBrain extends StandardEnchantment {
    public EnchantmentSmallBrain() {
        super(3, new int[]{60, 80, 100}, List.of(EnchantItemGroups.HELMET),
                new EnchantmentSource("Raffle of the Century", 3, 3),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 3, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <c>-" + (level - 2) * 5 + " <stat:intelligence> <7>and <a>+" + (level - 2) + " <stat:true_defense><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.INTELLIGENCE, (level - 2) * -5D)
                .withBase(ItemStatistic.TRUE_DEFENSE, level - 2D)
                .build();
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.BIG_BRAIN);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 21;
    }
}
