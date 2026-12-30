package net.swofty.type.skyblockgeneric.dungeon;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.ServerType;
import net.swofty.commons.ServiceType;
import net.swofty.commons.UnderstandableProxyServer;
import net.swofty.commons.party.FullParty;
import net.swofty.commons.protocol.objects.orchestrator.ChooseGameProtocol;
import net.swofty.commons.protocol.objects.orchestrator.GetServerForMapProtocol;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.proxyapi.ProxyService;
import net.swofty.type.generic.party.PartyManager;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;
import org.tinylog.Logger;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/** Takes a party from a menu or command into a fresh Catacombs instance. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CatacombsQueue {
    public static final int REQUIRED_COMBAT_LEVEL = 15;
    private static final ProxyService ORCHESTRATOR = new ProxyService(ServiceType.ORCHESTRATOR);
    private static final Set<UUID> QUEUING = ConcurrentHashMap.newKeySet();

    /** The unmet requirement of {@code player} for {@code floor}, or null if they may enter. */
    public static @Nullable String missingRequirement(SkyBlockPlayer player, CatacombsFloorDefinition floor) {
        if (player.getSkills().getCurrentLevel(SkillCategories.COMBAT) < REQUIRED_COMBAT_LEVEL) {
            return "Combat Level " + REQUIRED_COMBAT_LEVEL;
        }
        int level = floor.requiredLevel();
        return player.getDungeonData().catacombsLevel() < level ? "Catacombs Level " + level : null;
    }

    public static void start(SkyBlockPlayer player, CatacombsFloorDefinition floor) {
        if (!floor.playable()) {
            player.sendMessage("<c>This floor is not available yet!");
            return;
        }
        String missing = missingRequirement(player, floor);
        if (missing != null) {
            player.sendMessage("<c>You need {} to enter {} - {}!", missing,
                    floor.mode().displayName(), floor.floor().displayName());
            return;
        }
        if (!QUEUING.add(player.getUuid())) return;
        Thread.startVirtualThread(() -> {
            try {
                queue(player, floor);
            } catch (Exception exception) {
                Logger.error(exception, "Could not start {} {} for {}", floor.mode(), floor.floor(), player.getUsername());
                player.sendMessage("<c>Could not create a dungeon instance! Please try again later.");
            } finally {
                QUEUING.remove(player.getUuid());
            }
        });
    }

    private static void queue(SkyBlockPlayer player, CatacombsFloorDefinition floor) {
        FullParty party = PartyManager.getPartyFromPlayer(player);
        if (party != null && !party.getLeader().getUuid().equals(player.getUuid())) {
            player.sendMessage("<c>You are not the party leader!");
            return;
        }
        List<UUID> members = party == null ? List.of(player.getUuid()) : party.getParticipants();
        var rules = floor.rules();
        // Staff may enter alone, to test floors without a second account.
        boolean tooSmall = members.size() < rules.minimumPartySize() && !player.getRank().isEqualOrHigherThan(Rank.STAFF);
        if (tooSmall || members.size() > rules.maximumPartySize()) {
            player.sendMessage("<c>You need a party of {}-{} players to enter this dungeon!",
                    rules.minimumPartySize(), rules.maximumPartySize());
            return;
        }

        Object answer = ORCHESTRATOR.handleRequest(new GetServerForMapProtocol.GetServerForMapMessage(
                ServerType.SKYBLOCK_DUNGEON, null, floor.mode() + ":" + floor.floor() + ":" + members.size(), members.size())).join();
        if (!(answer instanceof GetServerForMapProtocol.GetServerForMapResponse response)
                || response.server() == null || response.gameId() == null) {
            player.sendMessage("<c>No dungeon servers are available! Please try again later.");
            return;
        }

        CompletableFuture.allOf(members.stream()
                .map(member -> ORCHESTRATOR.handleRequest(new ChooseGameProtocol.ChooseGameMessage(
                        member, response.server(), response.gameId())))
                .toArray(CompletableFuture[]::new)).orTimeout(3, TimeUnit.SECONDS).join();
        for (UUID member : members) {
            ProxyPlayer proxyPlayer = new ProxyPlayer(member);
            if (!proxyPlayer.isOnline().join()) continue;
            proxyPlayer.sendMessage("<sep>");
            proxyPlayer.sendMessage((floor.mode() == CatacombsMode.MASTER ? "{} <e>entered <c><l>MM</l> The Catacombs<e>, <e>{}<e>!"
                    : "{} <e>entered <a>The Catacombs<e>, <e>{}<e>!"), player.getFullDisplayName(), floor.floor().displayName());
            proxyPlayer.sendMessage("<sep>");
            UnderstandableProxyServer current = proxyPlayer.getServer().join();
            if (current == null || !current.uuid().equals(response.server().uuid())) {
                proxyPlayer.transferToWithIndication(response.server().uuid());
            }
        }
    }
}
