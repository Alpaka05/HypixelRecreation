package net.swofty.type.skyblockgeneric.commands;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.command.CommandParameters;
import net.swofty.type.generic.command.HypixelCommand;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.HollowWand;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@CommandParameters(labels = "wandinfo",
        description = "Shows the spells of the held Hollow Wand",
        usage = "/wandinfo",
        permission = Rank.DEFAULT,
        allowsConsole = false)
public class WandInfoCommand extends HypixelCommand {
    @Override
    public void registerUsage(MinestomCommand command) {
        command.addSyntax((sender, _) -> {
            if (!permissionCheck(sender)) return;
            SkyBlockPlayer player = (SkyBlockPlayer) sender;
            if (new SkyBlockItem(player.getItemInMainHand()).getItemType() != ItemType.HOLLOW_WAND) return;
            for (HollowWand.Spell spell : HollowWand.Spell.values()) player.sendMessage(spell.info());
        });
    }
}
