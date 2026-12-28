package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentGreenThumb extends StandardEnchantment implements PlayerStatisticEnchant {
    private static final double FORTUNE_PER_LEVEL = 0.05;
    private static final String SPECIAL_VISITOR = "spaceman";

    public EnchantmentGreenThumb() {
        super(1, new int[]{50, 100, 150, 200, 250}, List.of(EnchantItemGroups.EQUIPMENT),
                new EnchantmentSource(EnchantmentSource.SourceType.SKYMART, 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
    }

    @Override
    public String getDescription(int level) {
        return "Grants <a>" + format(level * FORTUNE_PER_LEVEL) + " <stat:farming_fortune> <7>per unique visitor served. (Excludes SPECIAL Visitors)";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        long visitors = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class).getValue()
                .getServedUniqueVisitors().stream()
                .filter(visitor -> !visitor.equalsIgnoreCase(SPECIAL_VISITOR))
                .count();
        return base(ItemStatistic.FARMING_FORTUNE, level * FORTUNE_PER_LEVEL * visitors);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 24;
    }
}
