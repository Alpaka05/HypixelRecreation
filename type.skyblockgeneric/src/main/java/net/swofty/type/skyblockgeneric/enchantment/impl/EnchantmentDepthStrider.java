package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentDepthStrider extends TableEnchantment {
    public EnchantmentDepthStrider() {
        super(3, null, new int[]{10, 20, 30}, List.of(EnchantItemGroups.BOOTS));
    }

    @Override
    public String getDescription(int level) {
        return "Reduces how much you are slowed in the water by <a>" + Math.round(slowReduction(level) * 100) + "%<7>.";
    }

    public static double slowReduction(int level) {
        return level / 3D;
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.FROST_WALKER);
    }
}
