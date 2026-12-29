package net.swofty.type.skyblockgeneric.community;

import net.swofty.type.generic.HypixelConst;
import net.minestom.server.tag.Tag;
import net.minestom.server.entity.GameMode;
import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;

@UtilityClass
public class BoosterCookies {
    public static final int BITS_PER_COOKIE = 4_800;
    private static final int BITS_PER_PAYOUT = 250;
    private static final long PAYOUT_INTERVAL = Duration.ofMinutes(30).toMillis();
    private static final long COOKIE_DURATION = Duration.ofDays(4).toMillis();
    private static final String COOKIE_EATER = "R25";
    private static final double MAGIC_FIND = 10;
    private static final double WISDOM = 25;
    private static final double GARDEN_FORTUNE_PER_LEVEL = 4;
    private static final Tag<Boolean> PERMAFLY = Tag.Transient("cookie_permafly");

    public static void second(SkyBlockPlayer player, long now) {
        updatePermafly(player);
        payOut(player, now);
    }

    public static void consume(SkyBlockPlayer player, long now) {
        if (!player.isBoosterCookieActive()) lastPayout(player).setValue(now);
        player.setBoosterCookieExpirationDate(Math.max(now, player.getBoosterCookieExpirationDate()) + COOKIE_DURATION);
        DatapointInteger available = available(player);
        int bits = (int) Math.round(BITS_PER_COOKIE * getMultiplier(player));
        int upFront = (int) (bits * AttributeEffectService.value(player, COOKIE_EATER) / 100);
        available.setValue(available.getValue() + bits - upFront);
        if (upFront > 0) player.addBits(upFront);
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
        DatapointLong lastPayout = lastPayout(player);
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
     * The cookie buff and the account upgrades that grant statistics.
     */
    public static ItemStatistics getStatistics(SkyBlockPlayer player) {
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        double magicFind = CommunityUpgrades.getLevel(player, CommunityUpgrade.MAGIC_FIND);
        if (player.isBoosterCookieActive()) {
            magicFind += MAGIC_FIND;
            ItemStatistic.WISDOM_STATS.forEach(wisdom -> statistics.withBase(wisdom, WISDOM));
        }
        int gardenLevel = CommunityUpgrades.getLevel(player, CommunityUpgrade.GARDEN_FARMING_FORTUNE);
        if (gardenLevel > 0 && HypixelConst.isGarden()) {
            statistics.withBase(ItemStatistic.FARMING_FORTUNE, GARDEN_FORTUNE_PER_LEVEL * gardenLevel);
        }
        return statistics.withBase(ItemStatistic.MAGIC_FIND, magicFind).build();
    }

    /** Flying at home, on the private island and in the garden. */
    private static void updatePermafly(SkyBlockPlayer player) {
        boolean atHome = HypixelConst.isIslandServer() || HypixelConst.isGarden();
        boolean allowed = atHome && !player.isGuest() && player.isBoosterCookieActive();
        boolean granted = player.hasTag(PERMAFLY);
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;
        if (allowed && !player.isAllowFlying()) {
            player.setTag(PERMAFLY, true);
            player.setAllowFlying(true);
        } else if (!allowed && granted) {
            player.removeTag(PERMAFLY);
            player.setFlying(false);
            player.setAllowFlying(false);
        }
    }

    private static DatapointLong lastPayout(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.LAST_BITS_PAYOUT, DatapointLong.class);
    }

    private static DatapointInteger available(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS_AVAILABLE, DatapointInteger.class);
    }
}
