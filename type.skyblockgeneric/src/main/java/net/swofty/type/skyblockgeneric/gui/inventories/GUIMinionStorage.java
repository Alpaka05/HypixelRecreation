package net.swofty.type.skyblockgeneric.gui.inventories;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import net.swofty.type.skyblockgeneric.item.updater.NonPlayerItemUpdater;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.List;

/** The part of a minion's items that no longer fits into the minion itself. */
@RequiredArgsConstructor
public class GUIMinionStorage extends StatelessView {
    private static final InventoryType SIZE = InventoryType.CHEST_3_ROW;
    private static final Duration REFRESH_INTERVAL = Duration.ofMillis(500);

    private final IslandMinionData.IslandMinion minion;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>(Text.key("gui_minion_storage.title"), SIZE);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        for (int slot = 0; slot < SIZE.getSize(); slot++) {
            int chestSlot = slot;
            layout.autoUpdating(slot, (_, _) -> render(chestSlot), (_, c) -> {
                ItemQuantifiable item = chestSlot < getChestSlots() ? minion.takeStack(minion.getOwnSlots() + chestSlot) : null;
                if (item == null) return;
                minion.collect((SkyBlockPlayer) c.player(), item);
                c.session(DefaultState.class).refresh();
            }, REFRESH_INTERVAL);
        }
    }

    private int getChestSlots() {
        return minion.getSlots() - minion.getOwnSlots();
    }

    private ItemStack.Builder render(int chestSlot) {
        if (chestSlot >= getChestSlots()) return ItemStacks.named(Material.WHITE_STAINED_GLASS_PANE, "");

        List<ItemQuantifiable> items = minion.getItemsInMinion();
        int index = minion.getOwnSlots() + chestSlot;
        return index < items.size()
                ? new NonPlayerItemUpdater(items.get(index).getItem()).getUpdatedItem()
                : ItemStack.AIR.builder();
    }
}
