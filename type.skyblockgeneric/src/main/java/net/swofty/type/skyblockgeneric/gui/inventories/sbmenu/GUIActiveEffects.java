package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import lombok.With;
import net.minestom.server.component.DataComponents;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.item.component.PotionContents;
import net.swofty.commons.skyblock.item.Rarity;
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
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.ActiveEffects;
import net.swofty.type.skyblockgeneric.potion.BrewingRecipes;
import net.swofty.type.skyblockgeneric.potion.GodPotion;
import net.swofty.type.skyblockgeneric.potion.PotionEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/** /effects, and with the Cookie Buff the menu to switch single effects off. */
public class GUIActiveEffects extends StatefulPaginatedView<GUIActiveEffects.Entry, GUIActiveEffects.State> {
    private final boolean toggles;

    public GUIActiveEffects(boolean toggles) {
        this.toggles = toggles;
    }

    @Override
    public State initialState() {
        return new State(List.of(), 0, Sort.ALPHABETICAL, Filter.ALL);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, ctx) -> Text.of("({}/{}) {}", state.page() + 1,
                Math.max(1, (int) Math.ceil(entries((SkyBlockPlayer) ctx.player(), state).size()
                        / (double) DEFAULT_SLOTS.length)),
                toggles ? "Toggle Potion Effects" : "Active Effects"), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        super.layout(layout, state.withEntries(entries((SkyBlockPlayer) ctx.player(), state)), ctx);
    }

    private static List<Entry> entries(SkyBlockPlayer player, State state) {
        ActiveEffects effects = ActiveEffectService.active(player);
        boolean god = effects.getGodPotionMs() > 0;
        List<Entry> entries = new ArrayList<>();
        for (ActiveEffect effect : effects.listed()) {
            boolean fromGod = god && GodPotion.contains(effect.type());
            if (state.filter() == Filter.MIXINS || state.filter() == Filter.GOD_POTION_EFFECTS && !fromGod
                    || state.filter() == Filter.NON_GOD_POTION_EFFECTS && fromGod) continue;
            entries.add(new Entry(effect.type().getLevelDisplay(effect.level()), effect.description(),
                    effect.remainingMs(), effect));
        }
        if (god && (state.filter() == Filter.ALL || state.filter() == Filter.MIXINS)) {
            effects.getMixins().forEach((mixin, remaining) -> entries.add(
                    new Entry(mixin.itemName(), mixin.getDescription(), remaining, null)));
        }
        entries.sort(state.sort() == Sort.DURATION ? Comparator.comparingLong(Entry::remainingMs).reversed()
                : Comparator.comparing(Entry::name));
        return entries;
    }

    @Override
    protected ItemStack.Builder renderItem(Entry entry, int index, HypixelPlayer player) {
        ActiveEffect effect = entry.effect();
        boolean off = effect != null
                && ActiveEffectService.active((SkyBlockPlayer) player).getDisabled().contains(effect.type());
        List<Text> lore = new ArrayList<>(Text.of("<7><wrap:34>{}</wrap>", Text.parseLenient(entry.description())).lines());
        lore.add(Text.literal(" "));
        lore.add(Text.of("<7>Remaining: <f>{}", PotionEffectService.formatClock(entry.remainingMs())));
        Rarity rarity = effect == null ? Rarity.RARE : BrewingRecipes.rarity(effect.level());
        lore.add(Text.literal(" "));
        if (toggles && effect != null) {
            lore.add(off ? Text.of("<c>DISABLED") : Text.of("<a>ENABLED"));
            lore.add(Text.of("<e>Click to toggle!"));
        } else {
            lore.add(Text.of("<color:{}><l>{}", rarity.getColor(), rarity.name()));
        }
        ItemStack.Builder item = ItemStacks.item(off ? Material.GLASS_BOTTLE : Material.POTION, 1,
                Text.of("<a>{}", entry.name()), lore);
        if (effect != null && !off) {
            PotionEffectType type = effect.type();
            item.set(DataComponents.POTION_CONTENTS, new PotionContents(null, type.getPotionColor(), List.of(), null));
        }
        return item;
    }

    @Override
    protected void onItemClick(ClickContext<State> click, ViewContext ctx, Entry entry, int index) {
        if (!toggles || entry.effect() == null) return;
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        ActiveEffectService.active(player).toggle(entry.effect().type());
        ActiveEffectService.refresh(player);
        ctx.session(State.class).refresh();
    }

    @Override
    protected void layoutCustom(ViewLayout<State> layout, State state, ViewContext ctx) {
        int count = ActiveEffectService.active((SkyBlockPlayer) ctx.player()).listed().size();
        layout.slot(4, ItemStacks.item(Material.POTION, """
                <a>Active Effects
                <7>View and manage all of your
                <7>active potion effects.

                <7>Drink Potions or splash them
                <7>on the ground to buff yourself!

                <7>Currently Active: <e>{}""", count));
        Components.back(layout, 48, ctx);
        Components.close(layout, 49);
        layout.slot(50, (s, _) -> selector("Sort", "Change how the active effects are", "sorted.", Sort.values(), s.sort()),
                (click, c) -> c.session(State.class).update(s -> s.withSort(next(Sort.values(), s.sort(), click))));
        layout.slot(51, (s, _) -> selector("Filter", "Change how the active effects are", "filtered.", Filter.values(), s.filter()),
                (click, c) -> c.session(State.class).update(s -> s.withFilter(next(Filter.values(), s.filter(), click)).withPage(0)));
    }

    private static <E extends Enum<E> & Option> ItemStack.Builder selector(String name, String first, String second,
                                                                          E[] options, E selected) {
        List<Text> lore = new ArrayList<>(List.of(Text.of("<7>{}", first), Text.of("<7>{}", second), Text.literal(" ")));
        for (E option : options) {
            lore.add(option == selected ? Text.of("<b>▶ {}", option.display()) : Text.of("<7>  {}", option.display()));
        }
        lore.addAll(List.of(Text.literal(" "), Text.of("<e>Click to change!"), Text.of("<b>Right-click to go backwards!")));
        return ItemStacks.item(Material.HOPPER, 1, Text.of("<a>{}", name), lore);
    }

    private static <E extends Enum<E>> E next(E[] options, E selected, ClickContext<State> click) {
        int step = click.click() instanceof Click.Right ? options.length - 1 : 1;
        return options[(selected.ordinal() + step) % options.length];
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
    protected boolean shouldFilterFromSearch(State state, Entry entry) {
        return false;
    }

    record Entry(String name, String description, long remainingMs, @Nullable ActiveEffect effect) {
    }

    private interface Option {
        String display();
    }

    enum Sort implements Option {
        ALPHABETICAL("Alphabetical"), DURATION("Duration");

        private final String display;

        Sort(String display) {
            this.display = display;
        }

        @Override
        public String display() {
            return display;
        }
    }

    enum Filter implements Option {
        ALL("All"), GOD_POTION_EFFECTS("God Potion Effects"), NON_GOD_POTION_EFFECTS("Non-God Potion Effects"), MIXINS("Mixins");

        private final String display;

        Filter(String display) {
            this.display = display;
        }

        @Override
        public String display() {
            return display;
        }
    }

    public record State(@With List<Entry> entries, int page, @With Sort sort, @With Filter filter)
            implements PaginatedView.PaginatedState<Entry> {
        @Override
        public List<Entry> items() {
            return entries;
        }

        @Override
        public State withPage(int page) {
            return new State(entries, page, sort, filter);
        }

        @Override
        public State withItems(List<Entry> items) {
            return withEntries(items);
        }
    }
}
