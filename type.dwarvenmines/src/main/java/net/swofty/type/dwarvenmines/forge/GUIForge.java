package net.swofty.type.dwarvenmines.forge;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointForge;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.time.Duration;
import java.util.List;

public class GUIForge extends StatelessView {
    private static final int FIRST_SLOT = 10;

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("The Forge", InventoryType.CHEST_4_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        for (int index = 0; index < ForgeService.MAX_SLOTS; index++) {
            int slot = index;
            layout.autoUpdating(FIRST_SLOT + slot,
                    (_, context) -> render((SkyBlockPlayer) context.player(), slot),
                    (_, context) -> click(context, slot),
                    Duration.ofSeconds(1));
        }
        Components.close(layout, 31);
    }

    private static ItemStack.Builder render(SkyBlockPlayer player, int slot) {
        DatapointForge.Process process = ForgeService.process(player, slot);
        if (process != null) {
            ItemStack.Builder item = PlayerItemUpdater.playerUpdate(player, process.item().getItemStack());
            return ItemStacks.appendLore(item, process.isFinished()
                    ? List.of(Text.empty(), Text.of("<7>Time Remaining: <a>Completed!"), Text.empty(), Text.of("<e>Click to claim!"))
                    : List.of(Text.empty(), Text.of("<7>Time Remaining: <a>{}",
                            StringUtility.formatTimeLeft(process.remainingMillis()))));
        }
        if (slot >= ForgeService.unlockedSlots(player)) {
            return ItemStacks.item(Material.RED_STAINED_GLASS_PANE, """
                    <c>Slot #{}
                    <7>Requires <5>Heart of the Mountain Tier {}<7>.""", slot + 1, ForgeService.requiredTier(slot));
        }
        return ItemStacks.item(Material.FURNACE, """
                <a>Slot #{}
                <7>This forge slot is empty.

                <e>Click to select a process!""", slot + 1);
    }

    private static void click(ViewContext ctx, int slot) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        DatapointForge.Process process = ForgeService.process(player, slot);
        if (process == null) {
            if (slot < ForgeService.unlockedSlots(player)) ctx.push(new GUIForgeRecipes(slot));
            return;
        }
        if (!process.isFinished()) return;
        if (!ForgeService.claim(player, slot)) {
            player.sendMessage("<c>Your inventory is full!");
            return;
        }
        player.sendMessage("<a>You claimed <f>{}<a>!", process.item().getDisplayNameText());
        ctx.session().refresh();
    }
}
