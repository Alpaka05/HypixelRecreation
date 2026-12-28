package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentPiercing extends TableEnchantment {
    public static final double EXTRA_TARGET_DAMAGE = 0.25;

    public EnchantmentPiercing() {
        super(1, CustomCollectionAward.PIERCING_DISCOUNT, new int[]{30}, List.of(EnchantItemGroups.BOW));
    }

    @Override
    public String getDescription(int level) {
        return "Arrows travel through enemies. The extra targets hit take <a>25% <7>of the damage.";
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 17;
    }
}
