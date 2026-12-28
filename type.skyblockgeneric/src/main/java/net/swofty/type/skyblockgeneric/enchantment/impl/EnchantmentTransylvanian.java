package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentTransylvanian extends StandardEnchantment {
    public static final double RANGE = 10;
    private static final int MAX_ENEMIES = 10;

    public EnchantmentTransylvanian() {
        super(4, new int[]{100, 150}, List.of(EnchantItemGroups.HELMET),
                new EnchantmentSource("Hemovibe Collection", 4, 4),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 4, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Heal <c>" + healthPerEnemy(level) + "❤<7>/s per enemy within <a>10 <7>blocks, up to <c>" + healthPerEnemy(level) * MAX_ENEMIES + "❤<7>/s.";
    }

    private static int healthPerEnemy(int level) {
        return (level - 3) * 2;
    }

    public static int healthPerSecond(int level, int enemies) {
        return healthPerEnemy(level) * Math.min(MAX_ENEMIES, enemies);
    }
}
