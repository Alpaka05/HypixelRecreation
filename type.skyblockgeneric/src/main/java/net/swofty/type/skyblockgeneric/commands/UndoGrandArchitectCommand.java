package net.swofty.type.skyblockgeneric.commands;

import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.building.BuildersWand;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(labels = "undograndarchitect",
        description = "Undoes the latest use of your Builder's Wand",
        usage = "/undograndarchitect",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class UndoGrandArchitectCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        command.addSyntax((sender, _) -> {
            if (!permissionCheck(sender)) return;
            BuildersWand.undo((SkyBlockPlayer) sender);
        });
    }
}
