package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentProjectileProtection extends ExperimentRewardEnchantment {
    public static final int DEFENSE_PER_LEVEL = 7;

    public EnchantmentProjectileProtection() {
        super("", EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + DEFENSE_PER_LEVEL * level + " <stat:defense> <7>against projectiles.";
    }
}
