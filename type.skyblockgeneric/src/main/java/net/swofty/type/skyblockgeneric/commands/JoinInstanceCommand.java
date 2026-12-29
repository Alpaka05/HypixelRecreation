package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.ArgumentWord;
import net.swofty.dungeons.catacombs.CatacombsAPI;
import net.swofty.dungeons.catacombs.CatacombsFloorDefinition;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.dungeon.CatacombsQueue;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;


@CommandParameters(labels = "joininstance joindungeon",
        description = "Enters a dungeon floor with your party",
        usage = "/joininstance <instance>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class JoinInstanceCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentWord instance = ArgumentType.Word("instance").from(CatacombsAPI.floors().stream()
                .map(JoinInstanceCommand::instanceName)
                .toArray(String[]::new));

        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            String name = context.get(instance);
            for (CatacombsFloorDefinition floor : CatacombsAPI.floors()) {
                if (instanceName(floor).equals(name)) CatacombsQueue.start((SkyBlockPlayer) sender, floor);
            }
        }, instance);
    }

    private static String instanceName(CatacombsFloorDefinition floor) {
        return (floor.mode() == CatacombsMode.MASTER ? "MASTER_" : "") + "CATACOMBS_" + floor.floor().name();
    }
}
