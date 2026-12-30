package net.swofty.type.skyblockgeneric.skilltree;

import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

import static net.swofty.type.skyblockgeneric.skilltree.HotmPerks.has;
import static net.swofty.type.skyblockgeneric.skilltree.HotmPerks.level;
import static net.swofty.type.skyblockgeneric.skilltree.HotmPerks.scaled;

/**
 * What the Heart of the Forest perks of a tree do.
 */
public final class HotfPerks {
    public static final int DAILY_GIFTS = 250;
    private static final int HALF_PARTNERS = 5;
    private static final double SPEED_CAP = 500;
    private static final double STRENGTH_CAP = 1_000;

    private HotfPerks() {
    }

    public static boolean onForagingIsland() {
        return onGalatea() || HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_THE_PARK;
    }

    public static boolean onGalatea() {
        return HypixelConst.getTypeLoader().getType() == ServerType.SKYBLOCK_GALATEA;
    }

    public static ItemStatistics statistics(SkyBlockPlayer player) {
        SkillTreeState tree = HotfService.activeTree(player);
        if (tree.isEmpty()) return ItemStatistics.empty();

        ItemStatistics statistics = statistics(tree, onForagingIsland());
        if (has(tree, "early_bird") && HotfService.giftsToday(player) < DAILY_GIFTS) {
            statistics = statistics.addBase(ItemStatistic.SWEEP, 20D).addBase(ItemStatistic.FORAGING_FORTUNE, 100D);
        }
        if (has(tree, "lottery")) {
            LotteryBuff buff = lotteryBuff(player);
            statistics = statistics.addBase(buff.getStatistic(), buff.getAmount());
        }
        double half = halfLevels(player, tree, "half_empty", "half_full") + halfLevels(player, tree, "half_full", "half_empty");
        return half == 0 ? statistics
                : statistics.addBase(ItemStatistic.SWEEP, half).addBase(ItemStatistic.FORAGING_FORTUNE, 2 * half);
    }

    public static ItemStatistics statistics(SkillTreeState tree, boolean foragingIsland) {
        boolean madness = has(tree, "foraging_madness");
        ItemStatistics.Builder statistics = ItemStatistics.builder()
                .withBase(ItemStatistic.SWEEP, level(tree, "sweep") + (madness ? 10D : 0))
                .withBase(ItemStatistic.FORAGING_FORTUNE, level(tree, "foraging_fortune") * 3D + (madness ? 50 : 0))
                .withBase(ItemStatistic.PRESSURE_RESISTANCE, (double) level(tree, "deep_waters"))
                .withBase(ItemStatistic.HUNTER_FORTUNE, (double) level(tree, "hunters_luck"))
                .withBase(ItemStatistic.RESPIRATION, (double) level(tree, "iron_lungs"))
                .withBase(ItemStatistic.FORAGING_WISDOM, scaled(tree, "efficient_forager", 5, 0.1));
        if (tree.level(HotfService.CENTER) >= 3) statistics.withAdditivePercentage(ItemStatistic.SWEEP, 5D);
        if (!foragingIsland) return statistics.build();

        statistics.withBase(ItemStatistic.FISHING_SPEED, scaled(tree, "forest_fisher", 5, 0.5))
                .withBase(ItemStatistic.SEA_CREATURE_CHANCE, scaled(tree, "forest_fisher", 1, 0.1))
                .withBase(ItemStatistic.STRENGTH, level(tree, "strength_boost") * 2D)
                .withBase(ItemStatistic.SPEED, (double) level(tree, "speed_boost"));
        double galateasMight = level(tree, "galateas_might") * 0.5;
        ItemStatistic.COMBAT_STATS.forEach(statistic -> statistics.withAdditivePercentage(statistic, galateasMight));
        return statistics.build();
    }

    private static double halfLevels(SkyBlockPlayer player, SkillTreeState tree, String perk, String counterpart) {
        int level = level(tree, perk);
        if (level == 0) return 0;
        return level * (double) SkyBlockGenericLoader.getLoadedPlayers().stream()
                .filter(other -> other != player && has(HotfService.activeTree(other), counterpart))
                .limit(HALF_PARTNERS).count();
    }

    /**
     * Forest Speed and Forest Strength, which depend on everything else the player has.
     */
    public static ItemStatistics convertStatistics(SkyBlockPlayer player, ItemStatistics total) {
        return convertStatistics(HotfService.activeTree(player), total);
    }

    static ItemStatistics convertStatistics(SkillTreeState tree, ItemStatistics total) {
        double converted = level(tree, "forest_speed") * 0.002 * Math.min(SPEED_CAP, total.getOverall(ItemStatistic.SPEED))
                + level(tree, "forest_strength") * 0.001 * Math.min(STRENGTH_CAP, total.getOverall(ItemStatistic.STRENGTH));
        return converted == 0 ? total
                : total.addBase(ItemStatistic.SWEEP, converted).addBase(ItemStatistic.FORAGING_FORTUNE, converted);
    }

    /**
     * How much more loot a Tree Gift holds.
     */
    public static double lootMultiplier(SkillTreeState tree, int giftsToday) {
        double percent = level(tree, "luck_of_the_forest") * 0.5 + (giftsToday < DAILY_GIFTS ? level(tree, "250_gifts") : 0);
        return 1 + percent / 100;
    }

    public static int whispersPerGift(SkillTreeState tree, int giftsToday) {
        return (tree.level(HotfService.CENTER) >= 3 ? 20 : 0)
                + (has(tree, "tree_whisperer") ? 200 : 0)
                + (has(tree, "250_gifts") && giftsToday < DAILY_GIFTS ? 20 : 0);
    }

    public static int whispersPerLog(SkillTreeState tree) {
        return tree.level(HotfService.CENTER) >= 3 ? 2 : 0;
    }

    public static boolean doublesEssence(SkillTreeState tree) {
        return rolls(level(tree, "essence_fortune") * 0.5);
    }

    public static boolean fellsWholeTree(SkillTreeState tree) {
        return rolls(level(tree, "two_for_one") * 0.25);
    }

    public static boolean ricochets(SkillTreeState tree) {
        return rolls(level(tree, "ricochet"));
    }

    private static boolean rolls(double percent) {
        return ThreadLocalRandom.current().nextDouble(100) < percent;
    }

    public static double contestPointMultiplier(SkyBlockPlayer player) {
        return 1 + level(HotfService.activeTree(player), "starlyn_supreme") * 0.002;
    }

    public static int abilityLevel(int centerLevel) {
        return centerLevel >= 2 ? 2 : 1;
    }

    public static int bonusTokens(int centerLevel) {
        return centerLevel >= 5 ? 2 : centerLevel >= 1 ? 1 : 0;
    }

    public static LotteryBuff lotteryBuff(SkyBlockPlayer player) {
        return LotteryBuff.forDay(player.getUuid(), SkyBlockCalendar.getElapsed() / SkyBlockCalendar.DAY);
    }
}
