package net.swofty.type.skyblockgeneric.commands;

import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.building.BlockZapper;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(labels = "undozap",
        description = "Undoes the latest use of your Block Zapper",
        usage = "/undozap",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class UndoZapCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        command.addSyntax((sender, _) -> {
            if (!permissionCheck(sender)) return;
            BlockZapper.undo((SkyBlockPlayer) sender);
        });
    }
}
