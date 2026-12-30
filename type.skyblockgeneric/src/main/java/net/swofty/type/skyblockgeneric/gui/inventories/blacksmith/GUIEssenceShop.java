package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.minestom.server.inventory.InventoryType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.EssenceShop;
import net.swofty.type.skyblockgeneric.gui.inventories.essence.GUIEssencePerkShop;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIEssenceShop extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Essence Shop", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        shop(layout, 21, EssenceShop.UNDEAD);
        shop(layout, 23, EssenceShop.WITHER);
    }

    private static void shop(ViewLayout<DefaultState> layout, int slot, EssenceShop shop) {
        layout.slot(slot, (_, context) -> ItemStacks.appendLore(
                        GUIEssencePerkShop.header(shop, (SkyBlockPlayer) context.player()),
                        List.of(Text.empty(), Text.of("<e>Click to view!"))),
                (_, context) -> context.push(new GUIEssencePerkShop(shop)));
    }
}
