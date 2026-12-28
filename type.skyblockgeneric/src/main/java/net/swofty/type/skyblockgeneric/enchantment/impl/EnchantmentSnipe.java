package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentSnipe extends TableEnchantment implements EventBasedEnchant {
    private static final int BLOCKS_PER_BONUS = 10;

    public EnchantmentSnipe() {
        super(3, CustomCollectionAward.SNIPE_DISCOUNT, new int[]{20, 25, 30, 0}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 4, 4),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 4, 4));
    }

    @Override
    public String getDescription(int level) {
        return "Arrows deal <a>+" + level + "% <7>damage for every <a>10 <7>blocks travelled.";
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        int steps = (int) (causer.getPosition().distance(receiver.getPosition()) / BLOCKS_PER_BONUS);
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, (double) steps * level).build();
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 6;
    }
}
