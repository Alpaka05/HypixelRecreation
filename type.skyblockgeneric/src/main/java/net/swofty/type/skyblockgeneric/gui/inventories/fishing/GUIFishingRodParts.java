package net.swofty.type.skyblockgeneric.gui.inventories.fishing;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulView;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.fishing.bayou.BayouChapterService;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingPartCategory;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.FishingRodMetadataComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * The selected rod never leaves the player's inventory, the view only remembers its slot. That way closing
 * the menu, disconnecting or browsing the guides can neither lose nor duplicate it.
 */
public class GUIFishingRodParts implements StatefulView<GUIFishingRodParts.State> {
    private static final int NO_ROD = -1;

    public record State(int rodSlot) {
    }

    @Override
    public State initialState() {
        return new State(NO_ROD);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Fishing Rod Parts", InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        SkyBlockItem rod = getRod(player, state);

        Components.fill(layout);
        Components.close(layout, 49);

        if (rod == null) {
            layout.slot(21, ItemStacks.item(Material.FISHING_ROD, """
                    <7>Place your <a>Fishing Rod <7>here!
                    <7>Click a <a>Fishing Rod <7>in your inventory
                    <7>to view and modify its <9>Rod Parts<7>."""));
        } else {
            layout.slot(21, player.getInventory().getItemStack(state.rodSlot()).builder(),
                (_, viewCtx) -> viewCtx.session(State.class).setState(new State(NO_ROD)));
        }

        layoutPart(layout, 22, FishingPartCategory.HOOK, "ථ Hook", new GUIHookGuide(), rod);
        layoutPart(layout, 23, FishingPartCategory.LINE, "ꨃ Line", new GUILineGuide(), rod);
        layoutPart(layout, 24, FishingPartCategory.SINKER, "࿉ Sinker", new GUISinkerGuide(), rod);

        layout.slot(50, ItemStacks.item(Material.BOOK, """
                <9>Rod Part Guide
                <7>View all of the <9>Rod Parts <7>that can be
                <7>applied to <a>Fishing Rods<7>! Can also be
                <7>accessed with <a>/rodparts<7>!

                <e>Click to view!"""), (_, viewCtx) -> viewCtx.push(new GUIRodPartGuide()));
    }

    private void layoutPart(ViewLayout<State> layout, int slot, FishingPartCategory category, String name,
                            View<?> guide, @Nullable SkyBlockItem rod) {
        FishingRodPartComponent part = rod == null ? null : FishingRodPartService.getPart(rod, category);
        if (part != null) {
            SkyBlockItem partItem = new SkyBlockItem(ItemType.valueOf(part.getItemId()));
            layout.slot(slot, ItemStacks.appendLore(FishingGuideStackFactory.buildRodPartStack(partItem), Text.of("""

                    <7>Removal Cost
                    <6>{:,} Coins

                    <e>Click to remove!""",
                FishingRodPartService.getRemovalCost(partItem.getAttributeHandler().getRarity())).lines()),
                (click, viewCtx) -> removePart(click.state(), category, viewCtx));
            return;
        }

        String plural = name.substring(name.indexOf(' ') + 1);
        layout.slot(slot, ItemStacks.item(Material.LIGHT_BLUE_STAINED_GLASS_PANE, """
                <9>{}
                {}

                <e>Click to browse {}s!""", name, rod == null
                ? Text.of("<7>Place a <a>Fishing Rod <7>in the slot to the\n<7>left to view and modify its <9>{}<7>!", plural)
                : Text.of("<7>Click a <9>{} <7>in your inventory to\n<7>apply it to your <a>Fishing Rod<7>!", plural),
            plural), (_, viewCtx) -> viewCtx.push(guide));
    }

    @Override
    public boolean onBottomClick(ClickContext<State> click, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ItemStack stack = player.getInventory().getItemStack(click.slot());
        if (stack.isAir()) {
            return false;
        }

        SkyBlockItem item = new SkyBlockItem(stack);
        if (item.hasComponent(FishingRodPartComponent.class)) {
            applyPart(click.state(), click.slot(), item.getComponent(FishingRodPartComponent.class), ctx);
        } else if (FishingRodPartService.supportsParts(item)) {
            ctx.session(State.class).setState(new State(click.slot()));
        } else if (item.hasComponent(FishingRodMetadataComponent.class) || stack.material() == Material.FISHING_ROD) {
            player.sendMessage("<c>That fishing rod does not support rod parts.");
        }
        return false;
    }

    private void applyPart(State state, int partSlot, FishingRodPartComponent part, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        SkyBlockItem rod = getRod(player, state);
        if (rod == null) {
            player.sendMessage("<c>Place a Fishing Rod in the slot first!");
            return;
        }
        if (player.getSkills().getCurrentLevel(SkillCategories.FISHING) < part.getRequiredFishingLevel()) {
            player.sendMessage("<c>You need Fishing Skill {} to apply this Rod Part!", part.getRequiredFishingLevel());
            return;
        }
        if (FishingRodPartService.getPart(rod, part.getCategory()) != null) {
            player.sendMessage("<c>Remove the Rod Part that is already applied first!");
            return;
        }

        ItemStack partStack = player.getInventory().getItemStack(partSlot);
        player.getInventory().setItemStack(partSlot, partStack.consume(1));
        FishingRodPartService.applyPart(rod, part);
        saveRod(player, state, rod);
        player.playSuccessSound();
        player.sendMessage("<a>Your rod is now equipped with a {}!", part.getDisplayName());
        BayouChapterService.onRodPartApplied(player, part.getItemId());
        onPartApplied(player, part);
        ctx.session(State.class).refresh();
    }

    protected void onPartApplied(SkyBlockPlayer player, FishingRodPartComponent part) {
    }

    private void removePart(State state, FishingPartCategory category, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        SkyBlockItem rod = getRod(player, state);
        FishingRodPartComponent part = rod == null ? null : FishingRodPartService.getPart(rod, category);
        if (part == null) {
            ctx.session(State.class).refresh();
            return;
        }

        SkyBlockItem partItem = new SkyBlockItem(ItemType.valueOf(part.getItemId()));
        int cost = FishingRodPartService.getRemovalCost(partItem.getAttributeHandler().getRarity());
        if (player.getCoins() < cost) {
            player.sendMessage("<c>You don't have enough coins!");
            return;
        }

        player.removeCoins(cost);
        FishingRodPartService.removePart(rod, category);
        saveRod(player, state, rod);
        player.addAndUpdateItem(partItem);
        player.playSuccessSound();
        ctx.session(State.class).refresh();
    }

    private static @Nullable SkyBlockItem getRod(SkyBlockPlayer player, State state) {
        if (state.rodSlot() == NO_ROD) {
            return null;
        }
        ItemStack stack = player.getInventory().getItemStack(state.rodSlot());
        if (stack.isAir()) {
            return null;
        }
        SkyBlockItem item = new SkyBlockItem(stack);
        return FishingRodPartService.supportsParts(item) ? item : null;
    }

    private static void saveRod(SkyBlockPlayer player, State state, SkyBlockItem rod) {
        player.getInventory().setItemStack(state.rodSlot(),
            PlayerItemUpdater.playerUpdate(player, rod.getItemStack()).build());
    }
}
