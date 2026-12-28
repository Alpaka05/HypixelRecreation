package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentDragonTracer extends TableEnchantment {
    public EnchantmentDragonTracer() {
        super(5, CustomCollectionAward.DRAGON_TRACER_DISCOUNT, new int[]{10, 20, 30, 40, 50}, List.of(EnchantItemGroups.BOW));
    }

    @Override
    public String getDescription(int level) {
        return "Arrows home towards dragons if they are within <a>" + range(level) + " <7>blocks.";
    }

    public static int range(int level) {
        return level * 2;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 8;
    }
}
