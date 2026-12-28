package net.swofty.type.skyblockgeneric.commands;

import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.IslandVisits;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;

@CommandParameters(labels = "sbkickall",
        description = "Kicks all guests from your island",
        usage = "/sbkickall",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class SbKickAllCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            SkyBlockPlayer player = (SkyBlockPlayer) sender;
            SkyBlockIsland island = player.getSkyBlockIsland();
            island.getGuests().forEach(guest -> IslandVisits.kick(island, guest));
            player.sendMessage("<a>Kicked all guests from your island!");
        });
    }
}
