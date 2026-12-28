package net.swofty.type.skyblockgeneric.commands;

import net.minestom.server.command.builder.arguments.ArgumentType;
import net.minestom.server.command.builder.arguments.ArgumentWord;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.dungeon.CatacombsQueue;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Arrays;

@CommandParameters(labels = "joininstance joindungeon",
        description = "Enters a dungeon floor with your party",
        usage = "/joininstance <instance>",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class JoinInstanceCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        ArgumentWord instance = ArgumentType.Word("instance").from(Arrays.stream(CatacombsFloor.values())
                .map(JoinInstanceCommand::instanceName)
                .toArray(String[]::new));

        command.addSyntax((sender, context) -> {
            if (!permissionCheck(sender)) return;
            String name = context.get(instance);
            for (CatacombsFloor floor : CatacombsFloor.values()) {
                if (instanceName(floor).equals(name)) CatacombsQueue.start((SkyBlockPlayer) sender, floor);
            }
        }, instance);
    }

    private static String instanceName(CatacombsFloor floor) {
        return "CATACOMBS_" + floor.name();
    }
}
