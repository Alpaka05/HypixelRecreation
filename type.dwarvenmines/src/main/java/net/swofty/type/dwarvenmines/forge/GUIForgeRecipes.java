package net.swofty.type.dwarvenmines.forge;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.PaginatedView;
import net.swofty.type.generic.gui.v2.StatefulPaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

@RequiredArgsConstructor
public class GUIForgeRecipes extends StatefulPaginatedView<ForgeRecipe, GUIForgeRecipes.State> {
    private final int forgeSlot;

    public record State(List<ForgeRecipe> items, int page) implements PaginatedView.PaginatedState<ForgeRecipe> {
        @Override
        public State withPage(int page) {
            return new State(items, page);
        }

        @Override
        public State withItems(List<ForgeRecipe> items) {
            return new State(items, page);
        }
    }

    @Override
    public State initialState() {
        return new State(ForgeRecipes.all(), 0);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return new ViewConfiguration<>("Select Process", InventoryType.CHEST_6_ROW);
    }

    @Override
    protected int[] getPaginatedSlots() {
        return DEFAULT_SLOTS;
    }

    @Override
    protected int getPreviousPageSlot() {
        return 45;
    }

    @Override
    protected int getNextPageSlot() {
        return 53;
    }

    @Override
    protected boolean shouldFilterFromSearch(State state, ForgeRecipe recipe) {
        return false;
    }

    @Override
    protected void layoutCustom(ViewLayout<State> layout, State state, ViewContext ctx) {
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
    }

    @Override
    protected ItemStack.Builder renderItem(ForgeRecipe recipe, int index, HypixelPlayer viewer) {
        SkyBlockPlayer player = (SkyBlockPlayer) viewer;
        List<Text> lore = ForgeRecipeLore.of(player, recipe);
        if (recipe.isUnlockedBy(player)) {
            lore.add(Text.empty());
            lore.add(Text.of("<e>Click to select!"));
        }
        return ItemStacks.appendLore(ForgeRecipeLore.icon(player, recipe), lore);
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, ForgeRecipe recipe, int index) {
        if (recipe.isUnlockedBy((SkyBlockPlayer) ctx.player())) ctx.push(new GUIForgeConfirm(forgeSlot, recipe));
    }
}
