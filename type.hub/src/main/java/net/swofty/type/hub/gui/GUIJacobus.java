package net.swofty.type.hub.gui;

import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags.GUIAccessoryBag;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUIJacobus extends StatelessView {
    private static final int UPGRADES_FOR_REGISTER = 5;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Accessory Bag Upgrades", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);
        layout.slot(11, (_, c) -> upgradeItem((SkyBlockPlayer) c.player()), (_, c) -> buy(c));
        layout.slot(15, ItemStacks.head("961a918c0c49ba8d053e522cb91abc74689367b4d8aa06bfc1ba9154730985ff", """
                <a>Accessory Bag Shortcut
                <7>Quickly access your accessory
                <7>bag from right here!

                <e>Click to open!"""), (_, c) -> c.push(new GUIAccessoryBag()));
    }

    private static ItemStack.Builder upgradeItem(SkyBlockPlayer player) {
        DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
        long cost = AccessoryBagService.jacobusCost(powers.getJacobusUpgrades());
        ItemStack.Builder item = ItemStacks.head("3b648b9a44e280bcdf25f4a66a97bd5c33542e5e82415e15b475c6b999b8d635", """
                <a>Accessory Bag Upgrades
                <7>Increase the size of your
                <7>accessory bag.

                <7>Redstone collection: <c>{} Slots
                <7>Elizabeth: <d>+{} Slots""", AccessoryBagService.collectionSlots(player),
                CommunityUpgrades.getLevel(player, CommunityUpgrade.ACCESSORY_BAG) * AccessoryBagService.SLOTS_PER_UPGRADE);
        if (powers.getJacobusUpgrades() > 0) {
            ItemStacks.appendLore(item, "<7>Jacobus: <6>+{} Slots",
                    powers.getJacobusUpgrades() * AccessoryBagService.SLOTS_PER_UPGRADE);
        }
        if (powers.getJacobusUpgrades() >= AccessoryBagService.MAX_JACOBUS_UPGRADES) return item;
        return ItemStacks.appendLore(item, """

                <7>Buying: <6>+{} Slots
                <7>Cost: <6>{} Coins

                {}""", AccessoryBagService.SLOTS_PER_UPGRADE, StringUtility.commaify(cost),
                player.getCoins() < cost ? Text.of("<c>Can't afford upgrade!") : Text.of("<e>Click to buy!"));
    }

    private static void buy(ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
        int bought = powers.getJacobusUpgrades();
        if (bought >= AccessoryBagService.MAX_JACOBUS_UPGRADES) {
            player.sendMessage("<c>You have reached the maximum amount of Jacobus upgrades! That was NOT a smart business decision.");
            return;
        }
        long cost = AccessoryBagService.jacobusCost(bought);
        if (player.getCoins() < cost) {
            player.sendMessage("<c>Can't afford upgrade!");
            return;
        }
        player.removeCoins(cost);
        powers.setJacobusUpgrades(bought + 1);
        AccessoryBagService.savePowers(player);
        player.playSuccessSound();
        ItemType register = ItemType.get("JACOBUS_REGISTER");
        if (bought + 1 == UPGRADES_FOR_REGISTER && register != null) player.addAndUpdateItem(register);
        ctx.session().refresh();
    }
}
