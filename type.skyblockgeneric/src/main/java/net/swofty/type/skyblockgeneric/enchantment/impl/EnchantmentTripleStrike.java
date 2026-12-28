package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentTripleStrike extends ExperimentRewardEnchantment implements EventBasedEnchant {
    private static final double[] BONUSES = {10, 20, 30, 40, 50};
    private static final int BOOSTED_HITS = 3;

    public EnchantmentTripleStrike() {
        super("", EnchantItemGroups.SWORD);
    }

    @Override
    public String getDescription(int level) {
        return "Increases melee damage dealt by <a>" + (int) bonus(level) + "% <7>for the first <a>three <7>hits on a mob.";
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SkyBlockMob mob) || mob.getHitsBy(causer.getUuid()) >= BOOSTED_HITS) {
            return ItemStatistics.empty();
        }
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, bonus(level)).build();
    }

    private static double bonus(int level) {
        return BONUSES[Math.min(level, BONUSES.length) - 1];
    }
}
