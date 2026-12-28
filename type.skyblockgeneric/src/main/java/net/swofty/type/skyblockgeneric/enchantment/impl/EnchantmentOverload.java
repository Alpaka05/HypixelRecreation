package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EnchantmentOverload extends StandardEnchantment {
    public EnchantmentOverload() {
        super(1, new int[]{50, 100, 150, 200, 250}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.CATACOMBS, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Increases <stat:critical_damage> <7>by <a>" + level + "% <7>and <stat:critical_chance> <7>by <a>" + level
                + "%<7>. Having a Critical chance above <a>100% <7>grants a chance to perform a <9>Mega Critical Hit <7>dealing <a>" + level * 10 + "% <7>extra damage.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.CRITICAL_DAMAGE, (double) level)
                .withBase(ItemStatistic.CRITICAL_CHANCE, (double) level)
                .build();
    }

    /** Critical chance above 100% is the chance for a Mega Critical Hit. */
    public static double megaCriticalMultiplier(int level, double criticalChance) {
        return ThreadLocalRandom.current().nextDouble(100) < criticalChance - 100 ? 1 + level / 10D : 1;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 33;
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 5;
    }
}
