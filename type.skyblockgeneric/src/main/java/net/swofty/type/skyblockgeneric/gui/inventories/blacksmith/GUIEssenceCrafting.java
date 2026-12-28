package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;

public class GUIEssenceCrafting extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Upgrade Item", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        layout.slot(20, ItemStacks.item(Material.WITHER_SKELETON_SKULL, """
                <a>Convert to Dungeon Items
                <7>Upgrade regular items to <b>Dungeon
                <b>Items <7>using <d>Essence<7>!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIDungeonizeItem()));
        layout.slot(24, ItemStacks.item(Material.DIAMOND_SWORD, """
                <a>Upgrade Items
                <7>Upgrade items using materials and
                <d>Essence <7>to improve their stats!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIUpgradeItem()));
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
    }
}
