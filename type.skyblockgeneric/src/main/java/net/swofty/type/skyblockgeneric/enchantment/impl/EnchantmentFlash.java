package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentFlash extends UltimateEnchantment {
    public EnchantmentFlash() {
        super(30, LOWER_COSTS, EnchantItemGroups.FISHING_ROD);
    }

    @Override
    public String getDescription(int level) {
        return "Gain a <a>" + level + "% <7>chance to instantly attract a fish.";
    }
}
