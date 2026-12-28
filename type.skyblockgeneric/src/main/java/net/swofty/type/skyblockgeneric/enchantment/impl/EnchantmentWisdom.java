package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentWisdom extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final int EXPERIENCE_LEVELS = 5;
    private static final int MAX_STEPS = 20;

    public EnchantmentWisdom() {
        super(27, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Gain <b>" + level + " <7>Intelligence for every <b>5 <7>levels of exp you have on you. Capped at <b>"
                + MAX_STEPS * level + " <7>Intelligence.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return base(ItemStatistic.INTELLIGENCE, level * Math.min(MAX_STEPS, player.getLevel() / EXPERIENCE_LEVELS));
    }
}
