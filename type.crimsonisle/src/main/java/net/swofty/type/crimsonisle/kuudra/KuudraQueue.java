package net.swofty.type.crimsonisle.kuudra;

import lombok.experimental.UtilityClass;
import net.minestom.server.MinecraftServer;
import net.swofty.commons.party.FullParty;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.party.PartyManager;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.tinylog.Logger;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/** Takes a player and their party into a fresh Kuudra run on this server. */
@UtilityClass
public class KuudraQueue {
    private static final int MAXIMUM_PARTY = 4;
    private static final Set<UUID> QUEUING = ConcurrentHashMap.newKeySet();

    public static void start(KuudraPlayer player, KuudraTier tier) {
        List<String> missing = KuudraProgress.missingRequirements(player, tier);
        if (!missing.isEmpty()) {
            player.sendMessage("<c>You do not meet the requirements for the {} Tier!", tier.getDisplayName());
            missing.forEach(line -> player.sendMessage("<c>✗ {}", line));
            return;
        }
        if (player.getRun() != null || !QUEUING.add(player.getUuid())) return;
        Thread.startVirtualThread(() -> {
            try {
                queue(player, tier);
            } catch (Exception exception) {
                Logger.error(exception, "Could not start Kuudra {} for {}", tier, player.getUsername());
                player.sendMessage("<c>Could not create an instance! Please try again later.");
            } finally {
                QUEUING.remove(player.getUuid());
            }
        });
    }

    private static void queue(KuudraPlayer leader, KuudraTier tier) throws Exception {
        FullParty party = PartyManager.getPartyFromPlayer(leader);
        if (party != null && !party.getLeader().getUuid().equals(leader.getUuid())) {
            leader.sendMessage("<c>You are not the party leader!");
            return;
        }
        List<UUID> members = party == null ? List.of(leader.getUuid()) : party.getParticipants();
        if (members.size() > MAXIMUM_PARTY) {
            leader.sendMessage("<c>You can only fight Kuudra with up to {} players!", MAXIMUM_PARTY);
            return;
        }
        KuudraRun run = KuudraRuns.create(tier, members.size());
        if (run == null) {
            leader.sendMessage("<c>No instances are available! Please try again later.");
            return;
        }
        run.getReady().get(20, TimeUnit.SECONDS);
        for (UUID member : members) {
            if (MinecraftServer.getConnectionManager().getOnlinePlayerByUuid(member) instanceof KuudraPlayer local) {
                if (local.getRun() != null || local.isInChallenge()) {
                    run.expectOneLess();
                    continue;
                }
                announce(new ProxyPlayer(member), leader, tier);
                run.enter(local);
                continue;
            }
            ProxyPlayer remote = new ProxyPlayer(member);
            if (!remote.isOnline().join()) {
                run.expectOneLess();
                continue;
            }
            KuudraRuns.invite(member, run);
            announce(remote, leader, tier);
            remote.transferToWithIndication(HypixelConst.getServerUUID());
        }
    }

    private static void announce(ProxyPlayer member, KuudraPlayer leader, KuudraTier tier) {
        member.sendMessage("<sep>");
        member.sendMessage("{} <e>entered <c>Kuudra's Hollow<e>, <e>{} Tier<e>!", leader.getFullDisplayName(), tier.getDisplayName());
        member.sendMessage("<sep>");
    }
}
