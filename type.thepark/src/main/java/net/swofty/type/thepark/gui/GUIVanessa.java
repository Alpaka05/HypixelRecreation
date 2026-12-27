package net.swofty.type.thepark.gui;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.thepark.ParkRain;

public class GUIVanessa extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Vanessa", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);

        layout.slot(13, (_, viewCtx) -> ItemStacks.item(Material.WATER_BUCKET, """
                <b>The Rainmaker
                <7>For a few coins, I'll conjure the rain!

                <7>Rain grants <b>+25 Fishing Speed<7>!

                <7>One minute of rain: <6>{:,} coins

                {}""", ParkRain.COINS_PER_MINUTE,
                canAfford(viewCtx) ? Text.of("<e>Click to buy!") : Text.of("<c>Can't afford rain!")), (_, viewCtx) -> {
            if (!canAfford(viewCtx) || !ParkRain.addMinute()) return;
            ((SkyBlockPlayer) viewCtx.player()).removeCoins(ParkRain.COINS_PER_MINUTE);
        });
    }

    private static boolean canAfford(ViewContext ctx) {
        return ((SkyBlockPlayer) ctx.player()).getCoins() >= ParkRain.COINS_PER_MINUTE;
    }
}
