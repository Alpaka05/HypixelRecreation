package net.swofty.type.dungeon.gui;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;

/** Lets the holder of a Revive Stone choose which dead teammate returns. */
@RequiredArgsConstructor
public class GUIReviveStone extends StatelessView {
    private static final int FIRST_SLOT = 11;

    private final CatacombsGame game;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Revive Stone", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);
        int slot = FIRST_SLOT;
        for (DungeonPlayer target : game.revivablePlayers()) {
            layout.slot(slot++, ItemStacks.head(target.getPlayerSkin(), "{}\n<e>Click to revive!", target.getFullDisplayName()), (_, c) -> {
                c.player().closeInventory();
                game.reviveWithStone((DungeonPlayer) c.player(), target);
            });
        }
    }
}
