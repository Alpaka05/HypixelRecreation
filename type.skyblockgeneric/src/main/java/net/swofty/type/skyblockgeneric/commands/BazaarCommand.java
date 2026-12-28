package net.swofty.type.skyblockgeneric.commands;

import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUISpecialBazaar;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.bazaar.BazaarCategories;
import net.swofty.type.skyblockgeneric.gui.inventories.bazaar.GUIBazaar;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(description = "Open the Bazaar", usage = "/bazaar", permission = Rank.DEFAULT,
    labels = "bazaar bz baz", allowsConsole = false)
public class BazaarCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        command.setDefaultExecutor((sender, _) -> {
            if (!permissionCheck(sender)) return;
            SkyBlockPlayer player = (SkyBlockPlayer) sender;
            if (!player.isBoosterCookieActive()) {
                player.sendMessage("<c>You need an active Booster Cookie to use /bazaar!");
                return;
            }
            if (player.isIronman()) player.openView(new GUISpecialBazaar());
            else new GUIBazaar(BazaarCategories.FARMING).open(player);
        });
    }
}
