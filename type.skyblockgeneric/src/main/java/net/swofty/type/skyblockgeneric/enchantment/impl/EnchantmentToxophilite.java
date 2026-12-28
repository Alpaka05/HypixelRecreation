package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentToxophilite extends StandardEnchantment {
    private static final int[] REQUIRED_COMBAT_XP = {
            0, 50_000, 100_000, 250_000, 500_000, 1_000_000, 1_500_000, 2_000_000, 2_500_000, 3_000_000
    };

    public EnchantmentToxophilite() {
        super(1, new int[]{25, 25, 25, 25, 25, 25, 25, 25, 25, 25}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.COMMUNITY_SHOP, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 1));
    }

    @Override
    public String getDescription(int level) {
        return "Gain <a>" + format(combatXpBoost(level)) + "% <7>extra Combat XP. Grants <9>+" + format(criticalChance(level)) + " <stat:critical_chance><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.CRITICAL_CHANCE, criticalChance(level));
    }

    private static double criticalChance(int level) {
        return 3 + level * 0.7;
    }

    /** From 3% to 10% in nine equal steps. */
    public static double combatXpBoost(int level) {
        return 3 + (level - 1) * 7 / 9D;
    }

    public static int levelFor(double combatXp) {
        int level = 1;
        while (level < REQUIRED_COMBAT_XP.length && combatXp >= REQUIRED_COMBAT_XP[level]) level++;
        return level;
    }
}
