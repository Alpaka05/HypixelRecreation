package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentUltimateWise extends UltimateEnchantment {
    private static final int PERCENT_PER_LEVEL = 10;

    public EnchantmentUltimateWise() {
        super(20, COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.LONG_SWORD,
                EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW, EnchantItemGroups.FISHING_ROD, EnchantItemGroups.TOOLS,
                EnchantItemGroups.PICKAXE, EnchantItemGroups.DRILL, EnchantItemGroups.HOE, EnchantItemGroups.AXE);
    }

    @Override
    public String getDescription(int level) {
        return "Reduces the ability mana cost of this item by <a>" + PERCENT_PER_LEVEL * level + "%<7>.";
    }

    public static int reduceManaCost(SkyBlockItem item, int manaCost) {
        int level = UltimateEnchantments.levelOn(item, EnchantmentType.ULTIMATE_WISE);
        return (int) Math.round(manaCost * (1 - PERCENT_PER_LEVEL * level / 100D));
    }
}
