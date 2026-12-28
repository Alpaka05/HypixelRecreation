package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentReflection extends StandardEnchantment {
    private static final int[] INTELLIGENCE_MULTIPLIERS = {2, 5, 10, 20, 30};

    public EnchantmentReflection() {
        super(1, new int[]{18, 26, 55, 79, 91}, List.of(EnchantItemGroups.CHESTPLATE),
                new EnchantmentSource("Rift Mirrorverse", 1, 5),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * 2 + " <stat:intelligence><7>. Grants <a>+" + level + " <stat:true_defense><7>. "
                + "When damaged by an arrow, deal <a>" + INTELLIGENCE_MULTIPLIERS[level - 1] + "x <7>your <stat:intelligence> <7>to its shooter.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.INTELLIGENCE, level * 2D)
                .withBase(ItemStatistic.TRUE_DEFENSE, (double) level)
                .build();
    }

    public static double reflectedDamage(int level, double intelligence) {
        return intelligence * INTELLIGENCE_MULTIPLIERS[level - 1];
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.THORNS);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 24;
    }
}
