package net.swofty.type.dungeon.gui;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.dungeon.run.CatacombsGame;
import net.swofty.type.dungeon.run.DungeonMember;
import net.swofty.type.dungeon.user.DungeonPlayer;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.dungeon.GUIDungeonClasses;

@RequiredArgsConstructor
public class GUIReadyUp extends StatelessView {
    private final CatacombsGame game;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Ready Up", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        GUIDungeonClasses.classSlots(layout, 11);
        layout.slot(31, (_, c) -> {
            DungeonMember member = game.member((DungeonPlayer) c.player());
            boolean ready = member != null && member.isReady();
            return ready
                    ? ItemStacks.item(Material.LIME_TERRACOTTA, "<a>Ready\n<7>Click to cancel!")
                    : ItemStacks.item(Material.RED_TERRACOTTA, "<c>Not Ready\n<7>Click to ready up!");
        }, (_, c) -> {
            game.toggleReady((DungeonPlayer) c.player());
            c.player().closeInventory();
        });
    }
}
