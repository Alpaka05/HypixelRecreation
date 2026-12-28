package net.swofty.type.hub.gui.maxwell;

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
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.BagPower;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class GUILearnPower extends StatelessView {
    static final Material ICON = Material.SLIME_BLOCK;
    private static final List<Integer> STONE_SLOTS = List.of(13, 14, 15, 22, 23, 24, 31, 32, 33);
    private static final List<String> PRAISES = List.of(
            "<7>{}<f>, that's an excellent power!",
            "I'm not so sure about this power, it's used by some dark wizards.",
            "A wise choice, <7>{}<f>!",
            "I've learned this power myself, <7>{}<f>.");

    @Override
    public ViewConfiguration<DefaultState> configuration() {
        return new ViewConfiguration<>("Learn Power From Stones", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        Components.fill(layout);
        layout.editableSlots(STONE_SLOTS);
        layout.slot(20, (_, c) -> learnButton(c), (_, c) -> learn(c));
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
        layout.slot(50, ItemStacks.item(Material.BOOK, """
                <a>Power Stones Guide
                <7>View all power stones and how to
                <7>acquire them!

                <e>Click to browse!"""), (_, c) -> c.push(new GUIPowerStonesGuide()));
    }

    private static ItemStack.Builder learnButton(ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        BagPower power = placedPower(ctx);
        Text status;
        if (power == null) status = Text.of("<c>Missing some stones!");
        else if (player.getAccessoryPowers().getLearned().contains(power)) status = Text.of("<c>You already know this power!");
        else if (!GUIMaxwell.meetsRequirement(player, power)) status = GUIMaxwell.requirement(power);
        else status = Text.of("<e>Click to learn the <a>{} <e>power!", power.getDisplayName());

        return ItemStacks.item(ICON, """
                {}
                <7>Fill all the slots on the right
                <7>with identical <9>Power Stones
                <7>to permanently unlock their
                <a>power<7>.

                {}""", Text.of(canLearn(player, power) ? "<a>Learn New Power" : "<c>Learn New Power"), status);
    }

    private static void learn(ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        BagPower power = placedPower(ctx);
        if (!canLearn(player, power)) return;

        STONE_SLOTS.forEach(slot ->
                ctx.inventory().setItemStack(slot, ctx.inventory().getItemStack(slot).consume(1)));
        AccessoryBagService.learn(player, power);
        player.playSuccessSound();
        player.sendMessage(Text.of("<e>[NPC] Maxwell<f>: {}",
                Text.of(PRAISES.get(ThreadLocalRandom.current().nextInt(PRAISES.size())), player.getUsername())));
        player.sendMessage("<e>Your selected power was set to <a>{}<e>!", power.getDisplayName());
        ctx.session().refresh();
    }

    private static boolean canLearn(SkyBlockPlayer player, @Nullable BagPower power) {
        return power != null && !player.getAccessoryPowers().getLearned().contains(power)
                && GUIMaxwell.meetsRequirement(player, power);
    }

    private static @Nullable BagPower placedPower(ViewContext ctx) {
        return BagPower.fromStones(STONE_SLOTS.stream()
                .map(slot -> new SkyBlockItem(ctx.inventory().getItemStack(slot))).toList());
    }

    @Override
    public boolean onBottomClick(ClickContext<DefaultState> click, ViewContext ctx) {
        return true;
    }

    @Override
    public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
        for (int slot : STONE_SLOTS) {
            ItemStack stack = ctx.inventory().getItemStack(slot);
            if (stack.isAir()) continue;
            ctx.inventory().setItemStack(slot, ItemStack.AIR);
            ((SkyBlockPlayer) ctx.player()).addAndUpdateItem(new SkyBlockItem(stack));
        }
    }
}
