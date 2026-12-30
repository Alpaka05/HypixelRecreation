package net.swofty.type.skyblockgeneric.foraging;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.minestom.server.MinecraftServer;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.ServerType;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.datapoints.DatapointInteger;
import net.swofty.type.skyblockgeneric.SkyBlockGenericLoader;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.skilltree.HotfPerks;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Every SkyBlock day is a new contest on Galatea. The coupons of a bracket wait at Agatha as soon as it is reached. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AgathaContest {
    private static final String AGATHA = "<e>[NPC] <b>Agatha<f>: ";
    private static final double POINTS_PER_FIG_LOG = 0.03;
    private static final double POINTS_PER_MANGROVE_LOG = 0.06;
    private static final int POINTS_PER_TREE_GIFT = 10;
    private static final int POINTS_PER_CATCH = 4;
    private static final int POINTS_PER_TREASURE = 25;

    private static final Map<UUID, Double> POINTS = new ConcurrentHashMap<>();
    private static long contestDay = -1;

    @RequiredArgsConstructor
    enum Bracket {
        COMMON(25, 10, "<f>"),
        UNCOMMON(250, 15, "<a>"),
        RARE(1_000, 20, "<9>"),
        EPIC(2_000, 25, "<5>"),
        LEGENDARY(3_000, 30, "<6>"),
        MYTHIC(5_000, 35, "<d>"),
        DIVINE(8_000, 40, "<b>"),
        SPECIAL(12_000, 45, "<c>");

        private final int points;
        final int coupons;
        private final String color;

        static @Nullable Bracket of(double points) {
            Bracket reached = null;
            for (Bracket bracket : values()) {
                if (points >= bracket.points) reached = bracket;
            }
            return reached;
        }
    }

    public static void start() {
        MinecraftServer.getSchedulerManager().buildTask(AgathaContest::tick).repeat(TaskSchedule.seconds(1)).schedule();
    }

    private static void tick() {
        long day = SkyBlockCalendar.getElapsed() / SkyBlockCalendar.DAY;
        if (day == contestDay) return;
        boolean firstContest = contestDay == -1;
        contestDay = day;
        if (firstContest) return;

        Map<UUID, Double> results = new HashMap<>(POINTS);
        POINTS.clear();
        results.forEach((uuid, points) -> {
            SkyBlockPlayer player = SkyBlockGenericLoader.getFromUUID(uuid);
            if (player == null || points < 1) return;
            player.sendMessage(AGATHA + "You earned a total of <b>{} <f>points!", StringUtility.commaify(points.intValue()));
            if (Bracket.of(points) != null) {
                player.sendMessage(AGATHA + "Come see me at <2>Murkwater Loch <f>to claim your rewards!");
            }
        });
    }

    public static void onLogs(SkyBlockPlayer player, ItemType log, int amount) {
        if (log == ItemType.FIG_LOG) addPoints(player, amount * POINTS_PER_FIG_LOG);
        if (log == ItemType.MANGROVE_LOG) addPoints(player, amount * POINTS_PER_MANGROVE_LOG);
    }

    public static void onTreeGift(SkyBlockPlayer player) {
        addPoints(player, POINTS_PER_TREE_GIFT);
    }

    public static void onCatch(SkyBlockPlayer player, CatchPayload payload) {
        addPoints(player, points(payload));
    }

    static double points(CatchPayload payload) {
        return switch (payload) {
            case CatchPayload.Multi(List<CatchPayload> payloads) ->
                    payloads.stream().mapToDouble(AgathaContest::points).max().orElse(0);
            case CatchPayload.Item item -> item.fromTreasure() ? POINTS_PER_TREASURE : POINTS_PER_CATCH;
            case CatchPayload.Coins _ -> POINTS_PER_TREASURE;
            default -> POINTS_PER_CATCH;
        };
    }

    private static void addPoints(SkyBlockPlayer player, double amount) {
        if (HypixelConst.getTypeLoader().getType() != ServerType.SKYBLOCK_GALATEA) return;
        amount *= HotfPerks.contestPointMultiplier(player);
        double points = POINTS.merge(player.getUuid(), amount, Double::sum);
        Bracket before = Bracket.of(points - amount);
        Bracket reached = Bracket.of(points);
        if (reached == before) return;

        DatapointInteger unclaimed = unclaimedCoupons(player);
        unclaimed.setValue(unclaimed.getValue() + reached.coupons - (before == null ? 0 : before.coupons));
        player.sendMessage(Text.of(AGATHA + "You reached the " + reached.color + "<l>{} </l><f>Bracket in my contest!", reached.name()));
    }

    /** @return how many coupons the player received */
    public static int claimCoupons(SkyBlockPlayer player) {
        DatapointInteger unclaimed = unclaimedCoupons(player);
        int coupons = unclaimed.getValue();
        if (coupons == 0) return 0;
        unclaimed.setValue(0);
        player.addAndUpdateItem(ItemType.AGATHA_COUPON, coupons);
        return coupons;
    }

    private static DatapointInteger unclaimedCoupons(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.AGATHA_COUPONS, DatapointInteger.class);
    }
}
