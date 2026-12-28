package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentStrongVitality extends StandardEnchantment implements PlayerStatisticEnchant {
    private static final int PERCENT_PER_LEVEL = 2;
    private static final int MAXIMUM = 30;

    public EnchantmentStrongVitality() {
        super(1, new int[]{30, 45, 60, 75, 90, 180, 240, 300, 360, 420}, List.of(EnchantItemGroups.ARMOR),
                new EnchantmentSource(EnchantmentSource.SourceType.KUUDRA, 1, 5),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 10));
    }

    @Override
    public String getDescription(int level) {
        return "Convert <a>" + level * PERCENT_PER_LEVEL + "% <7>of <stat:vitality> <7>used as <stat:strength> <7>for <a>10s<7>. (Max <a>" + MAXIMUM + " <stat:strength><7>).";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        double converted = player.getRecentlyUsedVitality() * level * PERCENT_PER_LEVEL / 100;
        return base(ItemStatistic.STRENGTH, Math.min(MAXIMUM, converted));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.HARDENED_VITALITY, EnchantmentType.VIVACIOUS_VITALITY, EnchantmentType.VAMPIRIC_VITALITY);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 22;
    }
}
