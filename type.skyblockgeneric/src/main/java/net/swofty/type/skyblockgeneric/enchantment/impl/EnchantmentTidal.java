package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentTidal extends StandardEnchantment {
    public static final int PERCENT_PER_LEVEL = 5;

    public EnchantmentTidal() {
        super(1, new int[]{25, 40, 55}, List.of(EnchantItemGroups.LEGGINGS),
                new EnchantmentSource("Lukas the Aquarist", 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 3));
    }

    @Override
    public String getDescription(int level) {
        return "Increases your <stat:defense> <7>by <a>+" + level * PERCENT_PER_LEVEL + "% <7>against <3>Sea Creatures<7>.";
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 13;
    }
}
