package net.swofty.type.skyblockgeneric.user;

import net.minestom.server.entity.GameMode;
import net.minestom.server.tag.Tag;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;

/** The Cookie Buff: four days per cookie in real time, and a pool of bits that is paid out while playing. */
public final class BoosterCookie {
    public static final long DURATION_MS = 4 * 86_400_000L;
    /** Without a Fame Rank; there is no fame in the project yet. */
    public static final int BITS_PER_COOKIE = 4_800;
    private static final int BITS_PER_PAYOUT = 250;
    private static final long PAYOUT_INTERVAL_MS = 30 * 60_000L;
    private static final Tag<Boolean> PERMAFLY = Tag.Transient("cookie_permafly");

    private BoosterCookie() {
    }

    public static void consume(SkyBlockPlayer player, long now) {
        if (!player.isBoosterCookieActive()) lastPayout(player).setValue(now);
        player.setBoosterCookieExpirationDate(Math.max(now, player.getBoosterCookieExpirationDate()) + DURATION_MS);
        DatapointInteger available = available(player);
        available.setValue(available.getValue() + BITS_PER_COOKIE);
    }

    public static int bitsAvailable(SkyBlockPlayer player) {
        return available(player).getValue();
    }

    /** Bits are only ever earned with the Cookie Buff and out of the pool the cookies have filled. */
    public static int earnBits(SkyBlockPlayer player, int amount) {
        DatapointInteger available = available(player);
        int earned = player.isBoosterCookieActive() ? Math.min(amount, available.getValue()) : 0;
        if (earned <= 0) return 0;
        available.setValue(available.getValue() - earned);
        player.addBits(earned);
        return earned;
    }

    public static void second(SkyBlockPlayer player, long now) {
        updatePermafly(player);
        if (!player.isBoosterCookieActive() || bitsAvailable(player) <= 0) return;
        DatapointLong last = lastPayout(player);
        if (now - last.getValue() < PAYOUT_INTERVAL_MS) return;
        last.setValue(now);
        earnBits(player, BITS_PER_PAYOUT);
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

    private static DatapointInteger available(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.BITS_AVAILABLE, DatapointInteger.class);
    }

    private static DatapointLong lastPayout(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.LAST_BITS_PAYOUT, DatapointLong.class);
    }
}
