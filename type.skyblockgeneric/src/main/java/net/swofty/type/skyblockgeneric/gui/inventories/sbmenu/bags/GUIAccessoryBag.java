package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags;

import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.HypixelSignGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulPaginatedView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryCatalog;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.recipe.GUIRecipe;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.InteractableComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Every accessory line has one place, which shows the accessory in the bag or, as gray dye, the one that is missing.
 * Missing ones are shown locked while all unlocked slots are in use.
 */
public class GUIAccessoryBag extends StatefulPaginatedView<GUIAccessoryBag.Entry, GUIAccessoryBag.State> {
    private static final Map<ItemType, Entry> MISSING = new ConcurrentHashMap<>();

    /** @param bagSlot where the accessory is stored in the bag, null if it is missing */
    public record Entry(SkyBlockItem accessory, @Nullable Integer bagSlot, String name) {
        private Entry(SkyBlockItem accessory, @Nullable Integer bagSlot) {
            this(accessory, bagSlot, accessory.getCleanName());
        }

        private ItemType type() {
            return accessory.getAttributeHandler().getPotentialType();
        }

        private @Nullable ItemType upgrade() {
            AccessoryRegistry.Tier current = AccessoryRegistry.tierOf(type());
            return AccessoryCatalog.families().getOrDefault(current.family(), List.of()).stream()
                    .filter(type -> AccessoryRegistry.tierOf(type).tier() > current.tier())
                    .findFirst().orElse(null);
        }
    }

    public enum Sort {
        ALPHABETICAL,
        RARITY,
        UPGRADES_FIRST,
        MISSING_FIRST
    }

    public record State(List<Entry> items, int page, Sort sort, String query) implements PaginatedState<Entry> {
        @Override
        public State withPage(int page) {
            return new State(items, page, sort, query);
        }

        @Override
        public State withItems(List<Entry> items) {
            return new State(items, page, sort, query);
        }
    }

    @Override
    public State initialState() {
        return new State(List.of(), 0, Sort.ALPHABETICAL, "");
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.key("gui_sbmenu.bags.accessory.title", state.page() + 1,
                Math.max(1, Math.ceilDiv(state.items().size(), DEFAULT_SLOTS.length))), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void onOpen(State state, ViewContext ctx) {
        refresh(ctx, state);
    }

    @Override
    protected void layoutCustom(ViewLayout<State> layout, State state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        layout.slot(4, (_, _) -> ItemStacks.head("961a918c0c49ba8d053e522cb91abc74689367b4d8aa06bfc1ba9154730985ff",
                Text.key("gui_sbmenu.bags.accessory_bag"),
                Text.keyLines("gui_sbmenu.bags.accessory.info.lore", StringUtility.commaify(player.getMagicalPower()),
                        player.getAccessoryBag().getAccessoryMap().size(), AccessoryBagService.totalSlots(player))));
        layout.slot(47, ItemStacks.item(Material.REDSTONE_TORCH, 1,
                Text.key("gui_sbmenu.bags.accessory.more_room"),
                Text.keyLines("gui_sbmenu.bags.accessory.more_room.lore")));
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
        layout.slot(50, ItemStacks.item(Material.OAK_SIGN, 1, Text.key("gui_sbmenu.bags.accessory.search"),
                        Text.keyLines("gui_sbmenu.bags.accessory.search.lore")),
                (_, c) -> new HypixelSignGUI(c.player()).open(new String[]{"Enter query", state.query()})
                        .thenAccept(query -> {
                            if (query != null) c.replace(this, new State(List.of(), 0, state.sort(), query));
                        }));
        layout.slot(51, sortItem(state.sort()), (click, c) -> {
            int direction = isRightClick(click.click()) ? -1 : 1;
            Sort next = Sort.values()[Math.floorMod(state.sort().ordinal() + direction, Sort.values().length)];
            refresh(c, new State(List.of(), 0, next, state.query()));
        });
    }

    @Override
    protected ItemStack.Builder renderItem(Entry entry, int index, HypixelPlayer viewer) {
        SkyBlockPlayer player = (SkyBlockPlayer) viewer;
        ItemStack.Builder item = PlayerItemUpdater.playerUpdate(player, entry.accessory().getItemStack());
        boolean locked = entry.bagSlot() == null && !AccessoryBagService.hasFreeSlot(player);
        if (entry.bagSlot() == null) {
            item = ItemStacks.item(locked ? Material.RED_STAINED_GLASS_PANE : Material.GRAY_DYE, 1, ItemStacks.nameText(item), ItemStacks.loreText(item));
        }
        List<Text> footer = new ArrayList<>();
        footer.add(Text.empty());
        if (locked) footer.add(Text.key("gui_sbmenu.bags.accessory.no_slot"));
        if (entry.bagSlot() != null) footer.add(Text.key("gui_sbmenu.bags.accessory.click_remove"));
        if (recipeOf(entry) != null && bagHandler(entry) == null) footer.add(Text.key("gui_sbmenu.bags.accessory.click_recipes"));
        return footer.size() == 1 ? item : ItemStacks.appendLore(item, footer);
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, Entry entry, int index) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        boolean stored = entry.bagSlot() != null && player.getAccessoryBag().getInSlot(entry.bagSlot()) == entry.accessory();
        if (isRightClick(click.click())) {
            BiConsumer<SkyBlockPlayer, Integer> handler = stored ? bagHandler(entry) : null;
            if (handler != null) {
                handler.accept(player, entry.bagSlot());
                ctx.session(State.class).refresh();
                return;
            }
            ItemType recipe = recipeOf(entry);
            if (recipe != null) ctx.push(new GUIRecipe(recipe));
            return;
        }
        if (!stored) return;
        if (!AccessoryBagService.takeOut(player, entry.bagSlot())) {
            player.sendMessage(Text.key("gui_sbmenu.bags.accessory.msg.inventory_full"));
            return;
        }
        refresh(ctx, click.state());
    }

    @Override
    public boolean onBottomClick(ClickContext<State> click, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        if (player.getInventory().getItemStack(click.slot()).isAir()) return false;

        switch (AccessoryBagService.placeFromInventory(player, click.slot())) {
            case PLACED -> refresh(ctx, click.state());
            case NOT_AN_ACCESSORY -> player.sendMessage(Text.key("gui_sbmenu.bags.accessory.msg.cannot_put"));
            case BAG_FULL -> player.sendMessage(Text.key("gui_sbmenu.bags.accessory.msg.full"));
            case BETTER_ONE_IN_BAG -> player.sendMessage(Text.key("gui_sbmenu.bags.accessory.msg.already_in_bag"));
        }
        return false;
    }

    private void refresh(ViewContext ctx, State state) {
        List<Entry> entries = entries((SkyBlockPlayer) ctx.player(), state.sort(), state.query());
        int lastPage = Math.max(0, Math.ceilDiv(entries.size(), DEFAULT_SLOTS.length) - 1);
        ctx.session(State.class).setState(state.withItems(entries).withPage(Math.min(state.page(), lastPage)));
    }

    private static List<Entry> entries(SkyBlockPlayer player, Sort sort, String query) {
        List<Entry> entries = new ArrayList<>();
        Set<String> stored = new HashSet<>();
        player.getAccessoryBag().getAccessoryMap().forEach((slot, accessory) -> {
            if (!AccessoryPower.isAccessory(accessory)) return;
            entries.add(new Entry(accessory, slot));
            stored.add(AccessoryRegistry.tierOf(accessory.getAttributeHandler().getPotentialType()).family());
        });
        AccessoryCatalog.families().forEach((family, types) -> {
            if (!stored.contains(family)) entries.add(MISSING.computeIfAbsent(types.getFirst(), type -> new Entry(new SkyBlockItem(type), null)));
        });

        String search = query.toLowerCase(Locale.ROOT);
        Comparator<Entry> byName = Comparator.comparing(Entry::name);
        return entries.stream()
                .filter(entry -> entry.name().toLowerCase(Locale.ROOT).contains(search))
                .sorted(switch (sort) {
                    case ALPHABETICAL -> byName;
                    case RARITY -> Comparator.comparing((Entry entry) -> AccessoryPower.rarityOf(entry.accessory()))
                            .reversed().thenComparing(byName);
                    case UPGRADES_FIRST -> Comparator
                            .comparing((Entry entry) -> entry.bagSlot() == null || entry.upgrade() == null)
                            .thenComparing(byName);
                    case MISSING_FIRST -> Comparator.comparing((Entry entry) -> entry.bagSlot() != null)
                            .thenComparing(byName);
                }).toList();
    }

    /** Accessories in the bag that can be switched or opened do that on a right-click, the others show their recipe. */
    private static @Nullable BiConsumer<SkyBlockPlayer, Integer> bagHandler(Entry entry) {
        return entry.bagSlot() != null && entry.accessory().hasComponent(InteractableComponent.class)
                ? entry.accessory().getComponent(InteractableComponent.class).getBagHandler() : null;
    }

    private static @Nullable ItemType recipeOf(Entry entry) {
        ItemType upgrade = entry.bagSlot() == null ? null : entry.upgrade();
        ItemType shown = upgrade == null ? entry.type() : upgrade;
        return SkyBlockRecipe.getFromType(shown).isEmpty() ? null : shown;
    }

    private static ItemStack.Builder sortItem(Sort selected) {
        List<Text> lore = new ArrayList<>(List.of(Text.empty()));
        for (Sort sort : Sort.values()) {
            lore.add(Text.of(sort == selected ? "<b>▶ {}" : "<7>   {}", StringUtility.toNormalCase(sort.name())));
        }
        lore.add(Text.empty());
        lore.add(Text.of("<b>Right-click to go backwards!"));
        lore.add(Text.of("<e>Click to switch!"));
        return ItemStacks.item(Material.HOPPER, 1, Text.of("<a>Sort"), lore);
    }

    private static boolean isRightClick(Click click) {
        return click instanceof Click.Right || click instanceof Click.RightShift;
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
    protected boolean shouldFilterFromSearch(State state, Entry entry) {
        return false;
    }
}
