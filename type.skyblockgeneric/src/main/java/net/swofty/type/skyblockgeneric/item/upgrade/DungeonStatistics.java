package net.swofty.type.skyblockgeneric.item.upgrade;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.dungeons.catacombs.CatacombsLevels;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.ItemAttributeHandler;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;

import java.util.EnumSet;
import java.util.Set;

/**
 * Inside The Catacombs a Dungeon item gets a boost by the Catacombs level and 10% per star, which are added
 * together. The boost replaces the 2% per star that count everywhere else. Master Stars add 5% each in Master Mode.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DungeonStatistics {
    private static final double BOOST_PER_STAR = 0.1;
    private static final double BOOST_PER_MASTER_STAR = 0.05;
    private static final Set<ItemStatistic> BOOSTED_BY_STARS_ONLY = EnumSet.of(ItemStatistic.MAGIC_FIND,
            ItemStatistic.TRUE_DEFENSE, ItemStatistic.CRITICAL_CHANCE, ItemStatistic.BONUS_ATTACK_SPEED,
            ItemStatistic.FEROCITY, ItemStatistic.ABILITY_DAMAGE, ItemStatistic.MENDING, ItemStatistic.FISHING_SPEED,
            ItemStatistic.SEA_CREATURE_CHANCE, ItemStatistic.ALCHEMY_WISDOM);
    private static final Set<ItemStatistic> NOT_BOOSTED = EnumSet.of(ItemStatistic.VITALITY,
            ItemStatistic.SWING_RANGE, ItemStatistic.HEALTH_REGENERATION);

    public static boolean isInDungeon() {
        return HypixelConst.getTypeLoader() != null
                && HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_DUNGEON;
    }

    /** @param statistics everything the item grants outside of dungeons */
    public static ItemStatistics boost(SkyBlockItem item, ItemStatistics statistics, int catacombsLevel) {
        return boost(item, statistics, catacombsLevel, 0, false);
    }

    /** @param basePercent by how much the base statistics of the item count more */
    public static ItemStatistics boost(SkyBlockItem item, ItemStatistics statistics, int catacombsLevel, double basePercent,
                                       boolean masterMode) {
        ItemAttributeHandler handler = item.getAttributeHandler();
        if (!handler.isDungeonItem()) return statistics;

        int stars = handler.getUpgradeLevel();
        double starMultiplier = 1 + stars * BOOST_PER_STAR
                + (masterMode ? ItemModifier.masterStars(item) * BOOST_PER_MASTER_STAR : 0);
        double catacombsMultiplier = starMultiplier + CatacombsLevels.statBoost(catacombsLevel) / 100D;
        double starredBase = 1 + stars * ItemAttributeHandler.STATISTICS_PER_UPGRADE_LEVEL;
        ItemStatistics base = handler.getBaseStatistics();
        ItemStatistics boosted = statistics;
        for (ItemStatistic statistic : ItemStatistic.values()) {
            double total = statistics.getBase(statistic);
            if (total == 0 || NOT_BOOSTED.contains(statistic)) continue;
            double withoutStars = total - base.getBase(statistic) * (1 - 1 / starredBase);
            double multiplier = BOOSTED_BY_STARS_ONLY.contains(statistic) ? starMultiplier : catacombsMultiplier;
            boosted = boosted.addBase(statistic, withoutStars * multiplier - total
                    + base.getBase(statistic) / starredBase * basePercent / 100);
        }
        return boosted;
    }
}
