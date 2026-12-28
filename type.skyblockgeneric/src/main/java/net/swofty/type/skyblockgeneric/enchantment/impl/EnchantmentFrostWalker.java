package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentFrostWalker extends TableEnchantment {
    public EnchantmentFrostWalker() {
        super(2, null, new int[]{15, 30}, List.of(EnchantItemGroups.BOOTS));
    }

    @Override
    public String getDescription(int level) {
        return "Ice blocks will be created below you when you walk above water in a radius of <a>" + level + " <7>blocks.";
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.DEPTH_STRIDER);
    }
}
