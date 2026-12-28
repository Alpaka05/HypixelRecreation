package net.swofty.type.hub.stonks;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.HypixelSignGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;

public class GUIStonksAuction implements View<GUIStonksAuction.State> {
    public record State(long minimumBid) {
    }

    public static void open(SkyBlockPlayer player) {
        StonksAuction.lookUp(player, StonksAuction.currentAuction()).whenComplete((response, error) -> {
            if (error != null || !response.success()) {
                player.sendMessage("<c>The Stonks Auction can't be reached right now, try again later!");
                return;
            }
            player.openView(new GUIStonksAuction(), new State(response.minimumBid()));
        });
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Stonks Auction", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.fill(layout);
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        long ownBid = StonksAuction.ownBid(player);

        List<Text> lore = new ArrayList<>();
        for (StonksAuction.Tier tier : StonksAuction.TIERS) {
            lore.add(Text.of("<a>▶ <6><l>TOP {:,}</l> <7>- <5>Stock of Stonks <8>x{}", tier.rank(), tier.stocks()));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<7>   Minimum Bid: <6>{:,} Coins", state.minimumBid()));
        lore.add(Text.empty());
        lore.add(ownBid == 0 ? Text.of("<7>Your current bid: <c>None") : Text.of("<7>Your current bid: <6>{:,} Coins", ownBid));
        lore.add(Text.of("<7>Auction ends in <e>{}", StringUtility.formatTimeLeft(StonksAuction.millisLeft())));
        lore.add(Text.empty());
        lore.add(Text.of("<c>Coins you bid are not returned!"));
        lore.add(Text.empty());
        lore.add(Text.of(ownBid == 0 ? "<e>Click to place a bid!" : "<e>Click to increase your bid!"));
        layout.slot(13, ItemStacks.item(Material.PAPER, 1, Text.of("<5>Stock of Stonks"), lore),
                (_, c) -> new HypixelSignGUI(c.player()).open(new String[]{"Enter your total", ""}).thenAccept(input -> {
                    if (input == null) return;
                    try {
                        StonksAuction.bid(player, Long.parseLong(input.replace(",", "").trim()), state.minimumBid());
                    } catch (NumberFormatException e) {
                        player.sendMessage("<c>That is not a valid amount of coins!");
                    }
                }));
        Components.close(layout, 31);
    }
}
