package net.swofty.type.skyblockgeneric.community;

import lombok.experimental.UtilityClass;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;

@UtilityClass
public class BoosterCookies {
    public static final int BITS_PER_COOKIE = 4_800;
    private static final int BITS_PER_PAYOUT = 250;
    private static final long PAYOUT_INTERVAL = Duration.ofMinutes(30).toMillis();
    private static final long COOKIE_DURATION = Duration.ofDays(4).toMillis();
    private static final double MAGIC_FIND = 15;
    private static final double WISDOM = 25;

    public static void start() {
        MinecraftServer.getSchedulerManager().submitTask(() -> {
            for (SkyBlockPlayer player : SkyBlockGenericLoader.getLoadedPlayers()) payOut(player, System.currentTimeMillis());
            return TaskSchedule.minutes(1);
        });
    }

    public static void consume(SkyBlockPlayer player, long now) {
        player.setBoosterCookieExpirationDate(Math.max(now, player.getBoosterCookieExpirationDate()) + COOKIE_DURATION);
        DatapointInteger available = available(player);
        available.setValue(available.getValue() + (int) Math.round(BITS_PER_COOKIE * getMultiplier(player)));
    }

    /**
     * Moves bits from the pool of eaten cookies into the purse, never more than the pool holds.
     */
    public static int earn(SkyBlockPlayer player, int baseBits) {
        if (!player.isBoosterCookieActive()) return 0;
        DatapointInteger available = available(player);
        int earned = Math.min(available.getValue(), (int) Math.round(baseBits * getMultiplier(player)));
        if (earned <= 0) return 0;
        available.setValue(available.getValue() - earned);
        player.addBits(earned);
        return earned;
    }

    static void payOut(SkyBlockPlayer player, long now) {
        DatapointLong lastPayout = player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.LAST_BITS_PAYOUT, DatapointLong.class);
        if (now - lastPayout.getValue() < PAYOUT_INTERVAL) return;
        if (earn(player, BITS_PER_PAYOUT) > 0) lastPayout.setValue(now);
    }

    public static int getAvailable(SkyBlockPlayer player) {
        return available(player).getValue();
    }

    public static double getMultiplier(SkyBlockPlayer player) {
        return CommunityShop.getRank(player).getBitsMultiplier();
    }

    /**
     * The cookie buff and the Magic Find account upgrade.
     */
    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        double magicFind = CommunityUpgrades.getLevel(player, CommunityUpgrade.MAGIC_FIND);
        if (player.isBoosterCookieActive()) {
            magicFind += MAGIC_FIND;
            for (SkillCategories skill : SkillCategories.values()) {
                ItemStatistic wisdom = skill.getWisdomStatistic();
                if (wisdom != null) statistics.withBase(wisdom, WISDOM);
            }
        }
        return statistics.withBase(ItemStatistic.MAGIC_FIND, magicFind).build();
    }

    private static DatapointInteger available(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS_AVAILABLE, DatapointInteger.class);
    }
}
