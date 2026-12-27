package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentSnipe extends ExperimentRewardEnchantment implements EventBasedEnchant {
    private static final int BLOCKS_PER_BONUS = 10;

    public EnchantmentSnipe() {
        super("Arrows deal <a>+{level}% <7>damage for every <a>10 <7>blocks traveled.", EnchantItemGroups.BOW);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        int steps = (int) (causer.getPosition().distance(receiver.getPosition()) / BLOCKS_PER_BONUS);
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, (double) steps * level).build();
    }
}
