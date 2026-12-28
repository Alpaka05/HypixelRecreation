package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentProtection extends TableEnchantment {
    private static final int[] DEFENSE = {4, 8, 12, 16, 20, 25, 30};

    public EnchantmentProtection() {
        super(5, CustomCollectionAward.PROTECTION_DISCOUNT, new int[]{10, 15, 20, 25, 30, 100, 200}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 6, 7),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 6, 7),
                new EnchantmentSource("Endstone Protector", 7, 7));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + DEFENSE[level - 1] + " <stat:defense><7>.";
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return base(ItemStatistic.DEFENSE, DEFENSE[level - 1]);
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.BLAST_PROTECTION, EnchantmentType.FIRE_PROTECTION, EnchantmentType.PROJECTILE_PROTECTION);
    }
}
