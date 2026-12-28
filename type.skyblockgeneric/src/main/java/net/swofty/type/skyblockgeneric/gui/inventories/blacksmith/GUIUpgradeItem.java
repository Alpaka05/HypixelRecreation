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

import java.util.ArrayList;
import java.util.List;

public class GUIUpgradeItem extends ItemSlotView {
    public GUIUpgradeItem() {
        super("Upgrade Item");
    }

    @Override
    protected boolean accepts(SkyBlockPlayer player, SkyBlockItem item) {
        ItemUpgrades.NextUpgrade next = ItemUpgrades.next(item);
        return next != null && ItemUpgrades.canAfford(player, next.requirements());
    }

    @Override
    protected ItemStack.Builder renderButton(SkyBlockPlayer player, SkyBlockItem item) {
        ItemUpgrades.NextUpgrade next = item.isAir() ? null : ItemUpgrades.next(item);
        if (next == null) {
            return ItemStacks.item(Material.ANVIL, """
                    <c>Upgrade Item
                    <7>Upgrades the level of items using
                    <7>materials and <d>Essence<7>, improving
                    <7>their stats. Place an item above to
                    <7>upgrade its level.""");
        }

        List<Text> lore = new ArrayList<>();
        lore.add(Text.of(next.prestige() ? "<7>Prestiges your item into:" : "<7>Upgrades your item to:"));
        lore.add(next.result().getDisplayNameText());
        if (next.prestige()) {
            lore.add(Text.empty());
            lore.add(Text.of("<c>The item loses all of its stars!"));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>Cost"));
        for (UpgradeRequirement requirement : next.requirements()) {
            lore.add(Text.of(ItemUpgrades.isMet(player, requirement) ? "{} <a>✔" : "{} <c>✖", ItemUpgrades.describe(requirement)));
        }
        lore.add(Text.empty());
        lore.add(Text.of(ItemUpgrades.canAfford(player, next.requirements())
                ? "<e>Click to " + (next.prestige() ? "prestige!" : "upgrade!")
                : "<c>You don't have the required items!"));
        return ItemStacks.item(Material.ANVIL, 1, Text.of(next.prestige() ? "<a>Prestige Item" : "<a>Upgrade Item"), lore);
    }

    @Override
    protected void onButtonClick(SkyBlockPlayer player, SkyBlockItem item, ViewContext ctx) {
        ItemUpgrades.NextUpgrade next = item.isAir() ? null : ItemUpgrades.next(item);
        if (next == null) return;
        if (!ItemUpgrades.pay(player, next.requirements())) {
            player.sendMessage("<c>You don't have the required items!");
            return;
        }

        replaceItem(player, ctx, next.result());
        player.playSuccessSound();
    }
}
