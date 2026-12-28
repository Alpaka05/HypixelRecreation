package net.swofty.type.hub.stonks;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.ServiceType;
import net.swofty.commons.protocol.objects.election.GetStonksRankProtocol;
import net.swofty.commons.protocol.objects.election.PlaceStonksBidProtocol;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.tinylog.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** One auction per SkyBlock month. The coins of a bid are gone; its rank decides on the Stock of Stonks. */
public final class StonksAuction {
    public static final List<Tier> TIERS = List.of(new Tier(100, 25), new Tier(500, 15), new Tier(1_000, 10),
            new Tier(2_500, 5), new Tier(5_000, 2));
    private static final int CONSOLATION = 1;
    private static final long TICK_MILLIS = 50;

    private static final ProxyService SERVICE = new ProxyService(ServiceType.ELECTION);
    private static final Set<UUID> WAITING = ConcurrentHashMap.newKeySet();

    private StonksAuction() {
    }

    public record Tier(int rank, int stocks) {
    }

    public static long currentAuction() {
        return SkyBlockCalendar.getElapsed() / SkyBlockCalendar.MONTH;
    }

    public static long millisLeft() {
        return (SkyBlockCalendar.MONTH - SkyBlockCalendar.getElapsed() % SkyBlockCalendar.MONTH) * TICK_MILLIS;
    }

    public static int stocksFor(long rank) {
        return TIERS.stream().filter(tier -> rank <= tier.rank()).mapToInt(Tier::stocks).findFirst().orElse(CONSOLATION);
    }

    public static long ownBid(SkyBlockPlayer player) {
        return bids(player).getValue().getOrDefault(String.valueOf(currentAuction()), 0L);
    }

    /** The bid of an auction that is over and still waits for its reward, null if there is none. */
    public static Long finishedAuction(SkyBlockPlayer player) {
        long current = currentAuction();
        return bids(player).getValue().keySet().stream().map(Long::valueOf).filter(auction -> auction < current)
                .findFirst().orElse(null);
    }

    public static CompletableFuture<GetStonksRankProtocol.GetStonksRankResponse> lookUp(SkyBlockPlayer player, long auction) {
        return SERVICE.<GetStonksRankProtocol.GetStonksRankMessage, GetStonksRankProtocol.GetStonksRankResponse>handleRequest(
                new GetStonksRankProtocol.GetStonksRankMessage(auction, profile(player)));
    }

    /** Raises the bid to the given total and takes the difference; it is paid back if the bid does not arrive. */
    public static void bid(SkyBlockPlayer player, long total, long minimum) {
        long auction = currentAuction();
        long previous = ownBid(player);
        long price = total - previous;
        if (total < minimum) {
            player.sendMessage("<c>The minimum bid is <6>{:,} Coins<c>!", minimum);
            return;
        }
        if (price <= 0) {
            player.sendMessage("<c>You already bid more than that!");
            return;
        }
        if (player.getCoins() < price) {
            player.sendMessage("<c>You don't have enough coins!");
            return;
        }
        if (!WAITING.add(player.getUuid())) return;

        player.removeCoins(price);
        setBid(player, auction, total);
        SERVICE.<PlaceStonksBidProtocol.PlaceStonksBidMessage, PlaceStonksBidProtocol.PlaceStonksBidResponse>handleRequest(
                new PlaceStonksBidProtocol.PlaceStonksBidMessage(auction, profile(player), total)).whenComplete((response, error) -> nextTick(() -> {
            WAITING.remove(player.getUuid());
            if (error == null && response.success()) {
                player.sendMessage(previous == 0
                        ? "<a>Successfully placed your Stonk bid of <6>{:,} Coins<a>!"
                        : "<a>Successfully increased your Stonk bid by <6>{:,} Coins<a>!", price);
                return;
            }
            if (error != null) Logger.error(error, "Failed to place a Stonks Auction bid");
            setBid(player, auction, previous);
            player.addCoins(price);
            player.sendMessage("<c>Your bid could not be placed, your coins were returned!");
        }));
    }

    public static void claim(SkyBlockPlayer player, long auction) {
        if (!WAITING.add(player.getUuid())) return;
        lookUp(player, auction).whenComplete((response, error) -> nextTick(() -> {
            WAITING.remove(player.getUuid());
            if (error != null || !response.success()) {
                player.sendMessage("<c>The Stonks Auction can't be reached right now, try again later!");
                return;
            }
            Long bid = bids(player).getValue().get(String.valueOf(auction));
            if (bid == null || !player.isOnline()) return;
            setBid(player, auction, 0);
            if (response.rank() == 0) {
                player.addCoins(bid);
                player.sendMessage("<c>Your bid could not be placed, your coins were returned!");
                return;
            }
            int stocks = stocksFor(response.rank());
            player.addAndUpdateItem(ItemType.STOCK_OF_STONKS, stocks);
            player.sendMessage("<a>You claimed <5>Stock of Stonks <8>x{}<a>!", stocks);
        }));
    }

    private static void nextTick(Runnable action) {
        MinecraftServer.getSchedulerManager().scheduleNextTick(action);
    }

    private static void setBid(SkyBlockPlayer player, long auction, long bid) {
        Map<String, Long> bids = new HashMap<>(bids(player).getValue());
        if (bid == 0) bids.remove(String.valueOf(auction));
        else bids.put(String.valueOf(auction), bid);
        bids(player).setValue(bids);
    }

    private static UUID profile(SkyBlockPlayer player) {
        return player.getProfiles().getCurrentlySelected();
    }

    private static DatapointMapStringLong bids(SkyBlockPlayer player) {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.STONKS_BID, DatapointMapStringLong.class);
    }
}
