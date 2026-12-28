package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class EnchantmentThorns extends TableEnchantment {
    private static final int PERCENT_PER_LEVEL = 3;

    public EnchantmentThorns() {
        super(3, CustomCollectionAward.THORNS_DISCOUNT, new int[]{15, 30, 45, 45}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource("Prickly Creeper", 4, 4));
    }

    @Override
    public String getDescription(int level) {
        return "Grants a <a>50% <7>chance to rebound <a>" + level * PERCENT_PER_LEVEL + "% <7>of damage dealt back at the attacker.";
    }

    /** @return the damage thrown back, every armor piece rolling on its own */
    public static double reboundDamage(List<Integer> levels, double damage) {
        int percent = 0;
        for (int level : levels) {
            if (ThreadLocalRandom.current().nextBoolean()) percent += level * PERCENT_PER_LEVEL;
        }
        return damage * percent / 100;
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.REFLECTION);
    }
}
