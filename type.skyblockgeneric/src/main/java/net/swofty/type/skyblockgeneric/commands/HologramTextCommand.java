package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentStringArray;
import net.minestom.server.command.builder.arguments.ArgumentType;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIHologram;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(labels = "hgl",
        description = "Sets the text of a Hologram line",
        usage = "/hgl <text>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class HologramTextCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentStringArray text = ArgumentType.StringArray("text");
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            GUIHologram.setText((SkyBlockPlayer) sender, String.join(" ", context.get(text)));
        }, text);
    }
}
