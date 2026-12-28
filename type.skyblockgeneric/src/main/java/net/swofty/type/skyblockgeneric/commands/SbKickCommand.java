package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentString;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.IslandVisits;
import net.swofty.type.skyblockgeneric.user.island.SkyBlockIsland;

@CommandParameters(labels = "sbkick",
        description = "Kicks a guest from your island",
        usage = "/sbkick <player>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class SbKickCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentString target = ArgumentType.String("player");
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            SkyBlockPlayer player = (SkyBlockPlayer) sender;
            SkyBlockIsland island = player.getSkyBlockIsland();
            String name = context.get(target);

            island.getGuests().stream().filter(guest -> guest.getUsername().equalsIgnoreCase(name)).findFirst()
                    .ifPresentOrElse(guest -> {
                        IslandVisits.kick(island, guest);
                        player.sendMessage("<a>Kicked {} from your island!", guest.getUsername());
                    }, () -> player.sendMessage("<c>{} is not a guest on your island!", name));
        }, target);
    }
}
