package net.swofty.type.hub.gui.kat;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.hub.npcs.NPCKat;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Holds the pet while it is open, and returns it on close unless Kat was hired. */
@RequiredArgsConstructor
public class GUIConfirmKat extends StatelessView {
    private final NPCKat kat;
    private final SkyBlockItem pet;
    private boolean petGone;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Confirm Hiring Kat", InventoryType.CHEST_3_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        layout.slot(11, (_, viewCtx) -> ItemStacks.item(Material.GREEN_TERRACOTTA, """
                <a>Confirm
                <c>WARNING: You will not be able to
                <c>retrieve your pet for {} and its
                <c>level will change as a result of the
                <c>rarity upgrade.""", StringUtility.formatTimeLeftWrittenOut(
                        KatService.duration((SkyBlockPlayer) viewCtx.player(), KatService.upgradeOf(pet)))), (_, viewCtx) -> {
            SkyBlockPlayer player = (SkyBlockPlayer) viewCtx.player();
            if (petGone) return;
            petGone = KatService.hire(player, pet);
            player.closeInventory();
            if (petGone) kat.onHired(player, pet);
        });
        layout.slot(15, ItemStacks.item(Material.RED_TERRACOTTA, "<c>Cancel"),
                (_, viewCtx) -> viewCtx.player().closeInventory());
    }

    @Override
    public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
        if (petGone) return;
        petGone = true;
        ((SkyBlockPlayer) ctx.player()).addAndUpdateItem(pet);
    }
}
