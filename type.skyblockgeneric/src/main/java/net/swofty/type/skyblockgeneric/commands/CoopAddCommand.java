package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentString;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.swofty.proxyapi.ProxyPlayer;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.data.mongodb.ProfilesDatabase;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.monogdb.CoopDatabase;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.UUID;

@CommandParameters(labels = "coopadd",
        description = "Invites a player to your current co-op",
        usage = "/coopadd <player>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class CoopAddCommand extends HypixelCommand {
    private static final int DEFAULT_MEMBERS = 5;

    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentString target = ArgumentType.String("player");
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            String name = context.get(target);
            Thread.startVirtualThread(() -> invite((SkyBlockPlayer) sender, name));
        }, target);
    }

    private static void invite(SkyBlockPlayer player, String name) {
        CoopDatabase.Coop coop = player.isCoop() ? CoopDatabase.getFromMember(player.getUuid()) : null;
        if (coop == null || !coop.members().contains(player.getUuid())) {
            player.sendMessage("<b>[Co-op] <c>You are not on a coop profile!");
            return;
        }
        if (name.equalsIgnoreCase(player.getUsername())) {
            player.sendMessage("<c>You can't invite yourself to a co-op!");
            return;
        }
        UUID uuid = ProfilesDatabase.fetchUUID(name);
        ProxyPlayer invited = uuid == null ? null : new ProxyPlayer(uuid);
        if (invited == null || !invited.isOnline().join()) {
            player.sendMessage("<b>[Co-op] <c>One or more of the players you specified are not online!");
            return;
        }
        if (CoopDatabase.getFromMember(uuid) != null) {
            player.sendMessage("<b>[Co-op] <c>One or more of the players you specified already have a co-op or an invite pending!");
            return;
        }

        int limit = DEFAULT_MEMBERS + CommunityUpgrades.getLevel(player, CommunityUpgrade.COOP_SLOTS);
        CoopDatabase.Coop updated = CoopDatabase.update(coop.coopUUID(), latest -> {
            if (latest.members().size() + latest.memberInvites().size() < limit) latest.addInvite(uuid);
        });
        if (updated == null || !updated.memberInvites().contains(uuid)) {
            player.sendMessage("<b>[Co-op] <c>Your co-op can't have more than {} players!", limit);
            return;
        }

        player.sendMessage("<b>[Co-op] <e>You invited {} to a SkyBlock co-op!", name);
        invited.sendMessage("<b>----------------------------------------");
        invited.sendMessage("{} <e>invited you to a SkyBlock co-op!", player.getFullDisplayName());
        invited.sendMessage("<hover:'<e>Click here to view the invite'><click:run:'/coopcheck'>" +
                "<6>Click here <e>to view!</click></hover>");
        invited.sendMessage("<b>----------------------------------------");
    }
}
