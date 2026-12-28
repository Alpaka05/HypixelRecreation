package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

/** Every other enchantment leaves the item, see {@link UltimateEnchantments#removeDisplaced}. */
public final class EnchantmentOneForAll extends UltimateEnchantment {
    private static final double DAMAGE_PERCENT = 500;

    public EnchantmentOneForAll() {
        super(38, new int[]{45}, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD);
    }

    @Override
    public String getDescription(int level) {
        return "Removes all other enchants but increases your weapon damage by <a>500%<7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return percent(ItemStatistic.DAMAGE, DAMAGE_PERCENT);
    }
}
