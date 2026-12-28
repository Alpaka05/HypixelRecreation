package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentHecatomb extends StandardEnchantment implements StackingEnchant, PlayerStatisticEnchant {
    private static final long[] REQUIRED_S_RUNS = {0, 2, 5, 10, 20, 30, 40, 60, 80, 100};

    public EnchantmentHecatomb() {
        super(1, new int[]{25, 25, 25, 25, 25, 25, 25, 25, 25, 25}, List.of(EnchantItemGroups.HELMET),
                new EnchantmentSource(EnchantmentSource.SourceType.COMMUNITY_SHOP, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 1));
    }

    @Override
    public String getDescription(int level) {
        return "Gain <a>+" + format(catacombsBoost(level)) + "% <c>Catacombs <7>XP & <a>+" + format(catacombsBoost(level) * 2)
                + "% <3>Class <7>XP, doubled on <b><l>S+</l> <7>runs. Grants <c>+" + format(healthPerTenLevels(level)) + "❤ <7>per 10 <c>Catacombs <7>levels.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return base(ItemStatistic.HEALTH, healthPerTenLevels(level) * (player.getDungeonData().catacombsLevel() / 10));
    }

    private static double healthPerTenLevels(int level) {
        return 2 + level * 0.6;
    }

    /** The Catacombs XP boost in percent. Class XP gets twice as much. */
    public static double catacombsBoost(int level) {
        return 0.2 + level * 0.08;
    }

    @Override
    public long[] getLevelRequirements() {
        return REQUIRED_S_RUNS;
    }

    @Override
    public String getProgressDescription(String amount) {
        return "Complete " + amount + " S Runs";
    }
}
