package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class GUISeaCreatureGuide extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Sea Creature Guide", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 49);
        Components.back(layout, 48, ctx);

        int level = ((SkyBlockPlayer) ctx.player()).getSkills().getCurrentLevel(SkillCategories.FISHING);
        layout.slot(4, ItemStacks.item(Material.BOOK, """
                <a>⚑ Sea Creature Guide
                <7>Your guide to the creatures of the
                <7>deep!

                <7>Beware, Sea Creatures spawn much
                <7>less often on your private island.

                <7>Your Fishing: <a>Level {}

                <8>Also accessible via /scg""", level));

        for (SeaCreatureCategory category : SeaCreatureCategory.values()) {
            layout.slot(category.getSlot(), category.icon(true),
                    (_, viewCtx) -> viewCtx.push(new GUISeaCreatureCategory(category)));
        }
    }
}
