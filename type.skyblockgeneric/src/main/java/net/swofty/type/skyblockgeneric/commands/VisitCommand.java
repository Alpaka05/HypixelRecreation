package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentString;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.island.IslandVisits;

@CommandParameters(labels = "visit",
        description = "Visits the island of another player",
        usage = "/visit <player>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class VisitCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentString target = ArgumentType.String("player");
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            IslandVisits.visit((SkyBlockPlayer) sender, context.get(target));
        }, target);
    }
}
