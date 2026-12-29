package net.swofty.type.skyblockgeneric.user.island;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.instance.SharedInstance;
import net.swofty.commons.ServerType;
import net.swofty.commons.data.SwoftyData;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.data.HypixelDataHandler;
import net.swofty.type.generic.data.datapoints.DatapointRank;
import net.swofty.type.generic.data.mongodb.ProfilesDatabase;
import net.swofty.type.generic.data.mongodb.UserDatabase;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.ProfileSwitcher;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.data.monogdb.IslandDatabase;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.SetParams;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Takes players to islands they do not own, on whichever server hosts them, and back home. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class IslandVisits {
    private static final String PENDING_PREFIX = "hsb:visit:";
    private static final int PENDING_SECONDS = 60;

    public record Visit(UUID owner, UUID profileId, UUID islandId) {
        String serialize() {
            return owner + ";" + profileId + ";" + islandId;
        }

        static Visit deserialize(String value) {
            String[] parts = value.split(";");
            return new Visit(UUID.fromString(parts[0]), UUID.fromString(parts[1]), UUID.fromString(parts[2]));
        }
    }

    public static void visit(SkyBlockPlayer player, String ownerName) {
        runAsync(player, () -> {
            UUID owner = ProfilesDatabase.fetchUUID(ownerName);
            UUID profileId = owner == null ? null : new UserDatabase(owner).getProfiles().getCurrentlySelected();
            if (profileId == null) {
                player.sendMessage("<c>Couldn't find a player with the name {}!", ownerName);
                return;
            }

            Visit visit = new Visit(owner, profileId, ProfileSwitcher.islandOf(profileId));
            if (visit.islandId().equals(player.getSkyBlockIsland().getIslandID())) {
                player.sendTo(ServerType.SKYBLOCK_ISLAND);
                return;
            }
            if (!new IslandDatabase(visit.islandId().toString()).exists()) {
                player.sendMessage("<c>This player doesn't have an island!");
                return;
            }

            UUID remoteHost = IslandHostLookup.findRemoteHost(visit.islandId());
            if (remoteHost == null && HypixelConst.isIslandServer()) {
                enter(player, visit);
                return;
            }

            storePending(player.getUuid(), visit);
            if (remoteHost != null) player.asProxyPlayer().transferToWithIndication(remoteHost);
            else player.asProxyPlayer().transferTo(ServerType.SKYBLOCK_ISLAND);
        });
    }

    /** Brings a player who just joined an island server to the island they asked for. Blocking. */
    public static void arrive(SkyBlockPlayer player) {
        Visit visit = takePending(player.getUuid());
        if (visit != null && enter(player, visit)) return;
        enterOwnIsland(player);
    }

    public static void returnHome(SkyBlockPlayer player) {
        runAsync(player, () -> {
            UUID remoteHost = IslandHostLookup.findRemoteHost(player.getSkyBlockIsland().getIslandID());
            if (remoteHost != null) {
                player.asProxyPlayer().transferToWithIndication(remoteHost);
                return;
            }
            enterOwnIsland(player);
        });
    }

    public static void kick(SkyBlockIsland island, SkyBlockPlayer guest) {
        island.getKickedGuests().add(guest.getUuid());
        guest.sendMessage("<c>You were kicked from this island!");
        returnHome(guest);
    }

    private static boolean enter(SkyBlockPlayer player, Visit visit) {
        SkyBlockIsland island = SkyBlockIsland.getOrCreate(visit.islandId(), visit.profileId());
        if (island.getKickedGuests().contains(player.getUuid())) {
            player.sendMessage("<c>You were kicked from this island!");
            return false;
        }
        if (!player.getRank().isStaff() && isFull(island, visit)) {
            island.releaseUnloaded();
            player.sendMessage("<c>This island is full!");
            return false;
        }

        SharedInstance instance = island.getSharedInstance().join();
        player.closeInventory();
        player.setVisitedIsland(island);
        player.getSkyBlockIsland().releaseUnloaded();
        move(player, instance);
        return true;
    }

    private static void enterOwnIsland(SkyBlockPlayer player) {
        SkyBlockIsland island = SkyBlockIsland.getOrCreate(
                player.getSkyBlockIsland().getIslandID(), player.getSkyblockDataHandler().getCurrentProfileId());
        SharedInstance instance = island.getSharedInstance().join();
        player.setSkyBlockIsland(island);
        player.setVisitedIsland(null);
        move(player, instance);
    }

    private static void move(SkyBlockPlayer player, SharedInstance instance) {
        if (player.getInstance() != instance) player.setInstance(instance, player.getRespawnPoint()).join();
        player.teleport(player.getRespawnPoint());
        HypixelConst.getTypeLoader().getTablistManager().nullifyCache(player);
        player.setReadyForEvents();
    }

    private static boolean isFull(SkyBlockIsland island, Visit visit) {
        int guests = island.getGuests().size();
        int rankLimit = getGuestLimit(getHighestRank(visit));
        if (guests < rankLimit) return false;
        SkyBlockDataHandler profile = SkyBlockDataHandler.getProfileOfOfflinePlayer(visit.owner(), visit.profileId());
        return guests >= rankLimit + CommunityUpgrades.getLevel(profile, CommunityUpgrade.GUESTS_LIMIT);
    }

    public static int getGuestLimit(Rank rank) {
        return switch (rank) {
            case STAFF, YOUTUBE -> 15;
            case MVP_PLUS_PLUS -> 7;
            case MVP_PLUS, MVP -> 5;
            case VIP_PLUS, VIP -> 3;
            case DEFAULT -> 1;
        };
    }

    private static Rank getHighestRank(Visit visit) {
        CoopDatabase.Coop coop = CoopDatabase.getFromMemberProfile(visit.profileId());
        List<UUID> owners = coop == null ? List.of(visit.owner()) : coop.members();
        return owners.stream()
                .map(owner -> HypixelDataHandler.getOfOfflinePlayer(owner)
                        .get(HypixelDataHandler.Data.RANK, DatapointRank.class).getValue())
                .min(Comparator.naturalOrder()).orElse(Rank.DEFAULT);
    }

    private static void storePending(UUID player, Visit visit) {
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            jedis.set(PENDING_PREFIX + player, visit.serialize(), SetParams.setParams().ex(PENDING_SECONDS));
        }
    }

    private static @Nullable Visit takePending(UUID player) {
        try (Jedis jedis = SwoftyData.jedisPool().getResource()) {
            String pending = jedis.getDel(PENDING_PREFIX + player);
            return pending == null ? null : Visit.deserialize(pending);
        }
    }

    private static void runAsync(SkyBlockPlayer player, Runnable task) {
        Thread.startVirtualThread(() -> {
            try {
                task.run();
            } catch (RuntimeException exception) {
                Logger.error(exception, "Failed to move {} between islands", player.getUuid());
                player.sendMessage("<c>Something went wrong, please try again.");
            }
        });
    }
}
