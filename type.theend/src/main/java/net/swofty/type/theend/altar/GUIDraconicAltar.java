package net.swofty.type.theend.altar;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class GUIDraconicAltar extends StatelessView {
    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Draconic Altar", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        Components.close(layout, 31);

        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        int essence = DraconicSacrifice.essence(new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getPotentialType());
        if (essence == 0) {
            layout.slot(13, ItemStacks.item(Material.BARRIER, 1, """
                    <c>Nothing to sacrifice
                    <7>Hold a piece of <6>Dragon Armor <7>or
                    <7>an <6>Aspect of the Dragons<7>!"""));
            return;
        }

        ItemStack.Builder offering = PlayerItemUpdater.playerUpdate(player, player.getItemInMainHand());
        layout.slot(13, ItemStacks.lore(offering, List.of(
                Text.of("<7>Reward"),
                Text.of("<d>{} Dragon Essence", essence),
                Text.empty(),
                Text.of("<e>Click to sacrifice!")
        )), (_, _) -> {
            DraconicSacrifice.sacrificeHeldItem(player);
            player.closeInventory();
        });
    }
}
