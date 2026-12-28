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

public class GUIDungeonBlacksmith extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Dungeon Blacksmith", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        layout.slot(20, ItemStacks.item(Material.BEACON, """
                <a>Salvage Items
                <7>Salvage weapons and armor for
                <7>materials.

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUISalvageItem()));
        layout.slot(24, ItemStacks.item(Material.DIAMOND_SWORD, """
                <a>Upgrade Items
                <7>Upgrade items using materials and
                <d>Essence <7>to improve their stats!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIUpgradeItem()));
    }
}
