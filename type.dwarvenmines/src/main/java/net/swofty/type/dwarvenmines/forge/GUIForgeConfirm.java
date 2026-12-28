package net.swofty.type.dwarvenmines.forge;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class GUIForgeConfirm extends StatelessView {
    private final int forgeSlot;
    private final ForgeRecipe recipe;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Confirm Process", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Components.fill(layout);
        layout.slot(13, ItemStacks.appendLore(ForgeRecipeLore.icon(player, recipe), ForgeRecipeLore.of(player, recipe)));
        layout.slot(20, ItemStacks.named(Material.LIME_TERRACOTTA, "<a>Confirm"), (_, context) -> {
            if (!ForgeService.start(player, forgeSlot, recipe)) {
                player.sendMessage("<c>You don't have the required items!");
                return;
            }
            context.navigator().popTo(2);
        });
        layout.slot(24, ItemStacks.named(Material.RED_TERRACOTTA, "<c>Cancel"), (_, context) -> context.pop());
        Components.close(layout, 31);
    }
}
