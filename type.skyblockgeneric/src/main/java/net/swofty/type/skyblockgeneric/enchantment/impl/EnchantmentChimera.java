package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentChimera extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final int PERCENT_PER_LEVEL = 20;

    public EnchantmentChimera() {
        super(31, COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET);
    }

    @Override
    public String getDescription(int level) {
        return "Copies <a>" + PERCENT_PER_LEVEL * level + "% <7>of your active pet's stats.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return ItemStatistics.multiply(player.getStatistics().enabledPetStatistics(), PERCENT_PER_LEVEL * level / 100D);
    }
}
