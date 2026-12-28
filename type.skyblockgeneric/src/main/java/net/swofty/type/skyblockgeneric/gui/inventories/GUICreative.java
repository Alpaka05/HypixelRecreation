package net.swofty.type.skyblockgeneric.gui.inventories;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.HypixelSignGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.Layouts;
import net.swofty.type.generic.gui.v2.PaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriItem;
import net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriItemCatalog;
import net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriItemFilter;
import net.swofty.type.skyblockgeneric.gui.inventories.centauri.GUICentauriCategories;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.TrackedUniqueComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.tinylog.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class GUICreative extends PaginatedView<CentauriItem, GUICreative.CreativeState> {

    @Override
    public ViewConfiguration<CreativeState> configuration() {
        return ViewConfiguration.withText(
                (state, ctx) -> {
                    int totalPages = Math.max(1, Math.ceilDiv(state.items().size(), DEFAULT_SLOTS.length));
                    return Text.key("gui_misc.creative.title", state.page() + 1, totalPages);
                },
                InventoryType.CHEST_6_ROW
        );
    }

    public static CreativeState createInitialState(SkyBlockPlayer player) {
        return createInitialState(player, "");
    }

    public static CreativeState createInitialState(SkyBlockPlayer player, String query) {
        return createState(player, CentauriItemFilter.NONE.withQuery(query));
    }

    public static CreativeState createState(SkyBlockPlayer player, CentauriItemFilter filter) {
        return new CreativeState(filter.apply(CentauriItemCatalog.items(player)), 0, filter);
    }

    @Override
    protected int[] getPaginatedSlots() {
        return DEFAULT_SLOTS;
    }

    @Override
    protected int getNextPageSlot() {
        return 53;
    }

    @Override
    protected int getPreviousPageSlot() {
        return 45;
    }

    @Override
    protected List<CentauriItem> getFilteredItems(CreativeState state) {
        return state.items();
    }

    @Override
    protected boolean shouldFilterFromSearch(CreativeState state, CentauriItem item) {
        return false;
    }

    @Override
    protected void layoutBackground(ViewLayout<CreativeState> layout, CreativeState state, ViewContext ctx) {
        layout.filler(Layouts.border(0, 53));
    }

    @Override
    protected void layoutCustom(ViewLayout<CreativeState> layout, CreativeState state, ViewContext ctx) {
        CentauriItemFilter filter = state.filter();
        if (state.items().isEmpty()) {
            layout.slot(22, ItemStacks.item(Material.RED_STAINED_GLASS_PANE, """
                    <c>No items found
                    <7>Right-click the buttons below to
                    <7>clear the search or a filter."""));
        }

        layout.slot(46, categoryItem(filter), (click, c) -> {
            if (isRightClick(click.click())) applyFilter(c, filter.withCategory(null));
            else c.replace(new GUICentauriCategories(), new GUICentauriCategories.State(state));
        });
        layout.slot(47, optionItem(Material.PAINTING, "Rarity", "Any Rarity", filter.rarity(), Rarity.values(),
                rarity -> Text.of("{}", rarity.getDisplayCapitalized())), (click, c) ->
                applyFilter(c, filter.withRarity(cycle(filter.rarity(), Rarity.values(), isRightClick(click.click())))));
        Components.back(layout, 48, ctx);
        layout.slot(49, (s, c) -> ItemStacks.item(Material.BARRIER, 1,
                        Text.key("gui_misc.creative.close_button"), List.of()),
                (_, c) -> c.player().closeInventory());
        layout.slot(50, searchItem(filter), (click, c) -> {
            if (isRightClick(click.click())) {
                applyFilter(c, filter.withQuery(""));
                return;
            }
            new HypixelSignGUI(c.player()).open(new String[]{"Enter query", ""}).thenAccept(line -> {
                if (line == null) return;
                c.replace(new GUICreative(), createState((SkyBlockPlayer) c.player(), filter.withQuery(line)));
            });
        });
        CentauriItemFilter.Sort[] sorts = CentauriItemFilter.Sort.values();
        layout.slot(51, optionItem(Material.HOPPER, "Sort", null, filter.sort(), sorts,
                sort -> Text.literal(sort.getDisplayName())), (click, c) -> applyFilter(c, filter.withSort(
                sorts[Math.floorMod(filter.sort().ordinal() + (isRightClick(click.click()) ? -1 : 1), sorts.length)])));
        layout.slot(52, ItemStacks.item(filter.unfinishedHidden() ? Material.GRAY_DYE : Material.LIME_DYE, """
                <a>Unfinished Items
                <7>Items that are configured but have
                <7>no effect on this server yet.

                <7>Currently: {}

                <e>Click to toggle!""", filter.unfinishedHidden() ? Text.of("<c>Hidden") : Text.of("<a>Shown")),
                (_, c) -> applyFilter(c, filter.withUnfinishedHidden(!filter.unfinishedHidden())));
    }

    private static void applyFilter(ViewContext ctx, CentauriItemFilter filter) {
        ctx.session(CreativeState.class).setState(createState((SkyBlockPlayer) ctx.player(), filter));
    }

    private static boolean isRightClick(Click click) {
        return click instanceof Click.Right || click instanceof Click.RightShift;
    }

    /** Steps through the options with {@code null}, meaning no restriction, in front of the first. */
    private static <T extends Enum<T>> T cycle(T selected, T[] options, boolean backwards) {
        int current = selected == null ? 0 : selected.ordinal() + 1;
        int next = Math.floorMod(current + (backwards ? -1 : 1), options.length + 1);
        return next == 0 ? null : options[next - 1];
    }

    private static ItemStack.Builder categoryItem(CentauriItemFilter filter) {
        return ItemStacks.item(filter.category() == null ? Material.CHEST : filter.category().getIcon(), """
                <a>Category
                <7>Only show items of one kind.

                <7>Selected: <b>{}

                <b>Right-click to show everything!
                <e>Click to choose!""", filter.category() == null ? "All Items" : filter.category().getDisplayName());
    }

    private static <T> ItemStack.Builder optionItem(Material icon, String name, String unrestricted, T selected,
                                                    T[] options, Function<T, Text> display) {
        List<Text> lore = new ArrayList<>(List.of(Text.empty()));
        if (unrestricted != null) lore.add(Text.of(selected == null ? "<b>▶ {}" : "<7>   {}", unrestricted));
        for (T option : options) {
            lore.add(Text.of(option == selected ? "<b>▶ {}" : "<7>   {}", display.apply(option)));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<b>Right-click to go backwards!"));
        lore.add(Text.of("<e>Click to switch!"));
        return ItemStacks.item(icon, 1, Text.of("<a>{}", name), lore);
    }

    private static ItemStack.Builder searchItem(CentauriItemFilter filter) {
        List<Text> lore = new ArrayList<>(Text.keyLines("gui_misc.creative.search_button.lore"));
        if (!filter.query().isBlank()) {
            lore.addFirst(Text.empty());
            lore.addFirst(Text.of("<7>Searching for: <b>{}", filter.query()));
            lore.add(Text.of("<b>Right-click to clear!"));
        }
        return ItemStacks.item(Material.OAK_SIGN, 1, Text.key("gui_misc.creative.search_button"), lore);
    }

    @Override
    protected ItemStack.Builder renderItem(CentauriItem item, int index, HypixelPlayer player) {
        SkyBlockItem displayItem = item.create();

        List<Text> lore = new ArrayList<>(List.of(Text.literal(" "), Text.key("gui_misc.creative.click_to_retrieve")));
        if (stackSize(displayItem) > 1) lore.add(Text.key("gui_misc.creative.right_click_stack"));

        return ItemStacks.appendLore(display(item, displayItem, (SkyBlockPlayer) player), lore);
    }

    private static ItemStack.Builder display(CentauriItem item, SkyBlockItem displayItem, SkyBlockPlayer player) {
        try {
            return PlayerItemUpdater.playerUpdate(player, displayItem.getItemStack());
        } catch (Exception exception) {
            Logger.error(exception, "Failed to render {} in the item list", item.name());
            return ItemStacks.item(item.material(), 1, Text.literal(item.name()), List.of(Text.of("<c>Failed to load lore!")));
        }
    }

    private static int stackSize(SkyBlockItem item) {
        return item.hasComponent(TrackedUniqueComponent.class) ? 1 : item.getMaterial().maxStackSize();
    }

    @Override
    protected void onItemClick(ClickContext<CreativeState> click, ViewContext ctx, CentauriItem item, int index) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        SkyBlockItem toGive = item.create();
        boolean stack = isRightClick(click.click()) && stackSize(toGive) > 1;

        if (stack) toGive.setAmount(stackSize(toGive));
        player.addAndUpdateItem(toGive);
        player.playSound(Sound.sound(Key.key("block.note_block.pling"), Sound.Source.PLAYER, 1.0f, 2.0f));
        player.sendMessage(Text.key(stack ? "gui_misc.creative.given_stack" : "gui_misc.creative.given_single",
                toGive.getDisplayNameText(player)));
    }

    public record CreativeState(List<CentauriItem> items, int page, CentauriItemFilter filter)
            implements PaginatedState<CentauriItem> {
        @Override
        public PaginatedState<CentauriItem> withPage(int page) {
            return new CreativeState(items, page, filter);
        }

        @Override
        public PaginatedState<CentauriItem> withItems(List<CentauriItem> items) {
            return new CreativeState(items, page, filter);
        }
    }
}
