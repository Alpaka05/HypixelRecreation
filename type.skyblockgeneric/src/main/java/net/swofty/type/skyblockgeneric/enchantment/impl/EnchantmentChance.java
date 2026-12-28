package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentChance extends TableEnchantment {
    public EnchantmentChance() {
        super(3, null, new int[]{15, 30, 45, 100, 200}, List.of(EnchantItemGroups.BOW),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 4, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Increases the chance of a Monster dropping an item by <a>" + dropChanceBonus(level) + "%<7>.";
    }

    public static int dropChanceBonus(int level) {
        return level * 15;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 11;
    }
}
