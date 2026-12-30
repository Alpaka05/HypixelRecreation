package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.number.ArgumentInteger;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.autopet.Autopet;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet.GUIAutopetRule;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(labels = "viewautopetrule", description = "Opens an Autopet rule", usage = "/viewautopetrule <rule>",
        permission = Rank.DEFAULT, allowsConsole = false)
public class ViewAutopetRuleCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentInteger rule = ArgumentType.Integer("rule");
        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            SkyBlockPlayer player = (SkyBlockPlayer) sender;
            int index = context.get(rule) - 1;
            if (index < 0 || index >= Autopet.data(player).getRules().size()) return;
            player.openView(new GUIAutopetRule(index));
        }, rule);
    }
}
