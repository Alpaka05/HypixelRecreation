package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentFirstImpression extends UltimateEnchantment {
    public EnchantmentFirstImpression() {
        super(14, COSTS, EnchantItemGroups.AXE);
    }

    @Override
    public String getDescription(int level) {
        return "Grants <2>+" + level + " <stat:sweep> <7>on melee Log Breaks, and your first melee Log Break on a tree grants you <2>+"
                + 2 * level + " <stat:sweep><7>.";
    }

    public static double sweep(SkyBlockItem axe, boolean firstBreakOnTree) {
        int level = UltimateEnchantments.levelOn(axe, EnchantmentType.FIRST_IMPRESSION);
        return firstBreakOnTree ? 3 * level : level;
    }
}
