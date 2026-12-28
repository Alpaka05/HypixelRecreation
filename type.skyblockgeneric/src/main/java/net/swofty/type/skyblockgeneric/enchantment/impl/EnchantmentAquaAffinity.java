package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentAquaAffinity extends TableEnchantment {
    public EnchantmentAquaAffinity() {
        super(1, null, new int[]{15}, List.of(EnchantItemGroups.HELMET));
    }

    @Override
    public String getDescription(int level) {
        return "Increases your underwater mining rate.";
    }
}
