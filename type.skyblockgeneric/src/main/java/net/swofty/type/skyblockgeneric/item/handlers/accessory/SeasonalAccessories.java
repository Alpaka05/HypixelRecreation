package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import org.jetbrains.annotations.Nullable;

/** The accessories whose bonus follows the SkyBlock calendar: the season or Jacob's Farming Contests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SeasonalAccessories {
    private static final int MONTHS_PER_SEASON = 3;

    public enum Season {
        SPRING, SUMMER, AUTUMN, WINTER
    }

    enum Fortune {
        FARMING("It is certain.", ItemStatistic.FARMING_FORTUNE, ItemStatistic.FARMING_WISDOM),
        FORAGING("Reply hazy, try again.", ItemStatistic.FORAGING_FORTUNE, ItemStatistic.FORAGING_WISDOM),
        MINING("Don't count on it.", ItemStatistic.MINING_FORTUNE, ItemStatistic.MINING_WISDOM),
        FISHING("As I see it, yes.", ItemStatistic.FISHING_SPEED, ItemStatistic.FISHING_WISDOM),
        COMBAT("My sources say no.", ItemStatistic.STRENGTH, ItemStatistic.COMBAT_WISDOM);

        private static final double AMOUNT = 25;

        private final String answer;
        private final ItemStatistic statistic;
        private final ItemStatistic wisdom;

        Fortune(String answer, ItemStatistic statistic, ItemStatistic wisdom) {
            this.answer = answer;
            this.statistic = statistic;
            this.wisdom = wisdom;
        }

        ItemStatistics statistics() {
            return ItemStatistics.builder().withBase(statistic, AMOUNT).withBase(wisdom, 1D).build();
        }
    }

    private static final long CONTEST_INTERVAL = 3L * SkyBlockCalendar.DAY;
    private static final List<ItemStatistic> CONTEST_CROPS = List.of(
            ItemStatistic.WHEAT_FORTUNE, ItemStatistic.CARROT_FORTUNE, ItemStatistic.POTATO_FORTUNE,
            ItemStatistic.PUMPKIN_FORTUNE, ItemStatistic.MELON_FORTUNE, ItemStatistic.SUGAR_CANE_FORTUNE,
            ItemStatistic.CACTUS_FORTUNE, ItemStatistic.COCOA_BEANS_FORTUNE, ItemStatistic.MUSHROOM_FORTUNE,
            ItemStatistic.NETHER_WART_FORTUNE);

    public static Season season() {
        return Season.values()[(SkyBlockCalendar.getMonth() - 1) / MONTHS_PER_SEASON];
    }

    /** The same answer for everyone during a season. */
    static Fortune fortune(int year, Season season) {
        return Fortune.values()[new Random(year * 31L + season.ordinal()).nextInt(Fortune.values().length)];
    }

    static ItemStatistics statistics(Set<ItemType> active) {
        ItemStatistics statistics = ItemStatistics.empty();
        if (active.contains(ItemType.MAGIC_8_BALL)) {
            statistics = ItemStatistics.add(statistics, fortune(SkyBlockCalendar.getYear(), season()).statistics());
        }
        if (active.contains(ItemType.ATMOSPHERIC_FILTER) && HypixelConst.isGarden()) {
            if (season() == Season.SPRING) statistics = statistics.addBase(ItemStatistic.FARMING_FORTUNE, 25D);
            if (season() == Season.SUMMER) statistics = statistics.addBase(ItemStatistic.FARMING_WISDOM, 20D);
        }
        double contestFortune = AccessoryEffects.best(active, AccessoryEffects.CONTEST_FORTUNE);
        ItemStatistic contestCrop = contestFortune > 0 ? contestCrop(SkyBlockCalendar.getElapsed()) : null;
        return contestCrop == null ? statistics : statistics.addBase(contestCrop, contestFortune);
    }

    /** The crop Anita's accessories favor during the current Jacob's Farming Contest, null between contests. */
    static @Nullable ItemStatistic contestCrop(long elapsed) {
        if (elapsed % CONTEST_INTERVAL >= SkyBlockCalendar.DAY) return null;
        List<ItemStatistic> scheduled = JacobContests.cropsAt(elapsed).stream().map(FarmingCrop::getFortune).toList();
        List<ItemStatistic> crops = scheduled.isEmpty() ? CONTEST_CROPS : scheduled;
        return crops.get(new Random(elapsed / CONTEST_INTERVAL).nextInt(crops.size()));
    }

    public static double pestChanceMultiplier(Set<ItemType> active) {
        return active.contains(ItemType.ATMOSPHERIC_FILTER) && season() == Season.AUTUMN ? 1.15 : 1;
    }

    public static List<String> lore() {
        Fortune current = fortune(SkyBlockCalendar.getYear(), season());
        List<String> lore = new ArrayList<>();
        for (Fortune fortune : Fortune.values()) {
            boolean active = fortune == current;
            lore.add((active ? "<d>✦ " : "<8>✧ ") + fortune.answer);
            lore.add((active ? "    <a>+" : "    <8>+") + (int) Fortune.AMOUNT + " " + fortune.statistic.getDisplayName());
            lore.add((active ? "    <a>+1 " : "    <8>+1 ") + fortune.wisdom.getDisplayName());
        }
        return lore;
    }
}
