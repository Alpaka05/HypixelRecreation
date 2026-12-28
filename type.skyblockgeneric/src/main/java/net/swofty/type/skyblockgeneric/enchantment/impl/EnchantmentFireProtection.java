package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentFireProtection extends TableEnchantment {
    public static final int TRUE_DEFENSE_PER_LEVEL = 2;

    public EnchantmentFireProtection() {
        super(5, CustomCollectionAward.FIRE_PROTECTION_DISCOUNT, new int[]{10, 15, 20, 25, 30, 100, 200}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource("Fireproof Witch", 6, 6),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 7));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * TRUE_DEFENSE_PER_LEVEL + " <stat:true_defense> <7>against fire and lava.";
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.PROTECTION, EnchantmentType.BLAST_PROTECTION, EnchantmentType.PROJECTILE_PROTECTION);
    }
}
