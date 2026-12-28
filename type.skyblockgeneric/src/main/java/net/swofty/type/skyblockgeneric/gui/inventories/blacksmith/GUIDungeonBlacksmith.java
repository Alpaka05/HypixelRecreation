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
        layout.slot(22, ItemStacks.item(Material.WITHER_SKELETON_SKULL, """
                <a>Essence Crafting
                <7>Upgrade items or convert regular
                <7>items into Dungeon items using
                <d>Essence<7>!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIEssenceCrafting()));
        layout.slot(24, ItemStacks.item(Material.EMERALD, """
                <a>Essence Shop
                <7>Trade <d>Essence <7>for special items!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIEssenceShop()));
    }
}
