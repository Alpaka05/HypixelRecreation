package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentBlastProtection extends TableEnchantment {
    public static final int DEFENSE_PER_LEVEL = 30;

    public EnchantmentBlastProtection() {
        super(5, CustomCollectionAward.BLAST_PROTECTION_DISCOUNT, new int[]{10, 15, 20, 25, 30, 100, 200}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 7));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * DEFENSE_PER_LEVEL + " <stat:defense> <7>against explosions.";
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.PROTECTION, EnchantmentType.FIRE_PROTECTION, EnchantmentType.PROJECTILE_PROTECTION);
    }
}
