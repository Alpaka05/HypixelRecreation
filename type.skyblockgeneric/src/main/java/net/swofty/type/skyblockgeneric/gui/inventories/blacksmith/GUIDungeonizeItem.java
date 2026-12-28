package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIDungeonizeItem extends ItemSlotView {
    public GUIDungeonizeItem() {
        super("Convert to Dungeon Item");
    }

    @Override
    protected boolean accepts(SkyBlockPlayer player, SkyBlockItem item) {
        UpgradeRequirement cost = ItemUpgrades.dungeonConversion(item);
        return cost != null && ItemUpgrades.isMet(player, cost);
    }

    @Override
    protected ItemStack.Builder renderButton(SkyBlockPlayer player, SkyBlockItem item) {
        UpgradeRequirement cost = item.isAir() ? null : ItemUpgrades.dungeonConversion(item);
        if (cost == null) {
            return ItemStacks.item(Material.ANVIL, """
                    <c>Convert to Dungeon Item
                    <7>Converts an item to a <b>Dungeon item<7>""");
        }

        boolean affordable = ItemUpgrades.isMet(player, cost);
        return ItemStacks.item(Material.ANVIL, 1, Text.of("<a>Convert to Dungeon Item"), List.of(
                Text.of("<7>Converts an item to a <b>Dungeon item<7>"),
                Text.empty(),
                Text.of("<7>Cost"),
                Text.of(affordable ? "{} <a>✔" : "{} <c>✖", ItemUpgrades.describe(cost)),
                Text.empty(),
                Text.of(affordable ? "<e>Click to convert!" : "<c>You don't have the required items!")));
    }

    @Override
    protected void onButtonClick(SkyBlockPlayer player, SkyBlockItem item, ViewContext ctx) {
        UpgradeRequirement cost = item.isAir() ? null : ItemUpgrades.dungeonConversion(item);
        if (cost == null) return;
        if (!ItemUpgrades.pay(player, List.of(cost))) {
            player.sendMessage("<c>You don't have the required items!");
            return;
        }

        SkyBlockItem converted = item.clone();
        converted.getAttributeHandler().setDungeonized(true);
        replaceItem(player, ctx, converted);
        player.playSuccessSound();
    }
}
