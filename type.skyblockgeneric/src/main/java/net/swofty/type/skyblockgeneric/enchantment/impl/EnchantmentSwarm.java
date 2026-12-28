package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentSwarm extends UltimateEnchantment implements EventBasedEnchant {
    private static final int PERCENT_PER_LEVEL = 2;
    private static final double RADIUS = 10;
    private static final int MAX_ENEMIES = 10;

    public EnchantmentSwarm() {
        super(35, LOWER_COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Increases your damage by <c>" + PERCENT_PER_LEVEL * level
                + "% <7>for each enemy within <e>10 <7>blocks. Maximum of <c>10 <7>enemies.";
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (causer.getInstance() == null) return ItemStatistics.empty();
        int enemies = AbilityDamage.mobsWithin(causer.getInstance(), causer.getPosition(), RADIUS).size();
        return percent(ItemStatistic.DAMAGE, PERCENT_PER_LEVEL * level * Math.min(MAX_ENEMIES, enemies));
    }
}
