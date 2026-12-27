package net.swofty.type.skyblockgeneric.gui.inventories.blacksmith;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.stream.IntStream;

/** A blacksmith menu that works on a single item placed into its slot, which is handed back on close. */
abstract class ItemSlotView extends StatelessView {
    private static final int ITEM_SLOT = 13;
    private static final int BUTTON_SLOT = 22;

    private final String title;

    protected ItemSlotView(String title) {
        this.title = title;
    }

    protected abstract boolean accepts(SkyBlockPlayer player, SkyBlockItem item);

    protected abstract ItemStack.Builder renderButton(SkyBlockPlayer player, SkyBlockItem item);

    protected abstract void onButtonClick(SkyBlockPlayer player, SkyBlockItem item, ViewContext ctx);

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(title, InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        layout.filler(IntStream.range(0, 54).filter(slot -> slot % 9 == 0 || slot % 9 == 8).boxed().toList(), (_, viewCtx) -> {
            SkyBlockItem item = placedItem(viewCtx);
            boolean accepted = !item.isAir() && accepts((SkyBlockPlayer) viewCtx.player(), item);
            return ItemStacks.named(accepted ? Material.LIME_STAINED_GLASS_PANE : Material.RED_STAINED_GLASS_PANE, "");
        });
        layout.editable(ITEM_SLOT);
        layout.slot(BUTTON_SLOT, (_, viewCtx) -> renderButton((SkyBlockPlayer) viewCtx.player(), placedItem(viewCtx)),
                (_, viewCtx) -> onButtonClick((SkyBlockPlayer) viewCtx.player(), placedItem(viewCtx), viewCtx));
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
    }

    protected void replaceItem(SkyBlockPlayer player, ViewContext ctx, SkyBlockItem item) {
        ctx.inventory().setItemStack(ITEM_SLOT, item.isAir() ? ItemStack.AIR
                : PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build());
        ctx.session().refresh();
    }

    private static SkyBlockItem placedItem(ViewContext ctx) {
        return new SkyBlockItem(ctx.inventory().getItemStack(ITEM_SLOT));
    }

    @Override
    public boolean onBottomClick(ClickContext<DefaultState> click, ViewContext ctx) {
        return true;
    }

    @Override
    public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
        ItemStack stack = ctx.inventory().getItemStack(ITEM_SLOT);
        if (stack.isAir()) return;
        ctx.inventory().setItemStack(ITEM_SLOT, ItemStack.AIR);
        ((SkyBlockPlayer) ctx.player()).addAndUpdateItem(new SkyBlockItem(stack));
    }
}
