package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentRespite extends StandardEnchantment implements PlayerStatisticEnchant {
    private static final int REGENERATION_PER_LEVEL = 3;

    public EnchantmentRespite() {
        super(1, new int[]{10, 20, 30, 40, 50}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource("Bayou Sludge", 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.EXPERIMENTS, 3, 3),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level * REGENERATION_PER_LEVEL + " <stat:health_regeneration> <7>while out of combat.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return player.isInCombat() ? ItemStatistics.empty()
                : base(ItemStatistic.HEALTH_REGENERATION, level * REGENERATION_PER_LEVEL);
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.REJUVENATE);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 23;
    }
}
