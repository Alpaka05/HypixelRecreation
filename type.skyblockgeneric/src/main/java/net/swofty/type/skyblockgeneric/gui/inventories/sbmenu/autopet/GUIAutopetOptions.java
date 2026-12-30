package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.autopet;

import lombok.RequiredArgsConstructor;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.PaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.autopet.AutopetOptions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;
import java.util.function.BiConsumer;

@RequiredArgsConstructor
public class GUIAutopetOptions extends PaginatedView<AutopetOptions.Option, GUIAutopetOptions.OptionState> {
    private final AutopetOptions options;
    private final BiConsumer<ViewContext, String> onSelect;

    public static void open(ViewContext ctx, AutopetOptions options, BiConsumer<ViewContext, String> onSelect) {
        ctx.push(new GUIAutopetOptions(options, onSelect), new OptionState(options.list((SkyBlockPlayer) ctx.player()), 0));
    }

    @Override
    public ViewConfiguration<OptionState> configuration() {
        return new ViewConfiguration<>(options.title(), InventoryType.CHEST_6_ROW);
    }

    @Override
    protected int[] getPaginatedSlots() {
        return DEFAULT_SLOTS;
    }

    @Override
    protected ItemStack.Builder renderItem(AutopetOptions.Option option, int index, HypixelPlayer player) {
        return ItemStacks.appendLore(option.icon().render(), "\n<e>Click to select!");
    }

    @Override
    protected void onItemClick(ClickContext<OptionState> click, ViewContext ctx, AutopetOptions.Option option, int index) {
        onSelect.accept(ctx, option.id());
    }

    @Override
    protected boolean shouldFilterFromSearch(OptionState state, AutopetOptions.Option option) {
        return false;
    }

    @Override
    protected void layoutCustom(ViewLayout<OptionState> layout, OptionState state, ViewContext ctx) {
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
    }

    @Override
    protected int getPreviousPageSlot() {
        return 45;
    }

    @Override
    protected int getNextPageSlot() {
        return 53;
    }

    public record OptionState(List<AutopetOptions.Option> items, int page) implements PaginatedState<AutopetOptions.Option> {
        @Override
        public OptionState withPage(int page) {
            return new OptionState(items, page);
        }

        @Override
        public OptionState withItems(List<AutopetOptions.Option> items) {
            return new OptionState(items, page);
        }
    }
}
