package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentTitanKiller extends ExperimentRewardEnchantment implements EventBasedEnchant {
    private static final double[] BONUSES = {2, 4, 6, 8, 10, 12, 14};
    private static final double[] CAPS = {6, 12, 18, 24, 40, 60, 80};

    public EnchantmentTitanKiller() {
        super("", EnchantItemGroups.SWORD, EnchantItemGroups.LONG_SWORD, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt by <a>" + (int) BONUSES[level - 1] + "% <7>for every <a>100 <stat:defense> "
                + "<7>your target has up to <a>" + (int) CAPS[level - 1] + "%<7>.";
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SkyBlockMob mob)) return ItemStatistics.empty();

        double defense = Math.max(0, mob.getBaseStatistics().getOverall(ItemStatistic.DEFENSE));
        double bonus = Math.min(defense / 100 * BONUSES[level - 1], CAPS[level - 1]);
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, bonus).build();
    }
}
