package net.swofty.type.skyblockgeneric.gui.inventories.hex;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.With;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.tag.Tag;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.Components;
import net.swofty.type.generic.gui.v2.StatefulView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector.InstantBuyOffer;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gems.GemstoneSlots;
import net.swofty.type.skyblockgeneric.gui.inventories.experiments.GUIExperienceBottles;
import net.swofty.type.skyblockgeneric.hex.HexIngredient;
import net.swofty.type.skyblockgeneric.hex.HexInventories;
import net.swofty.type.skyblockgeneric.hex.HexOffer;
import net.swofty.type.skyblockgeneric.hex.HexOffers;
import net.swofty.type.skyblockgeneric.hex.HexOffers.Combination;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/**
 * The Hex. All of its menus are pages of this one view, so that {@link #held} is the only place the item is in:
 * the slots merely show it, and whatever ends the view hands it back.
 */
public final class GUIHex implements StatefulView<GUIHex.State> {
    private static final int MAIN_ITEM_SLOT = 22;
    private static final int PAGE_ITEM_SLOT = 19;
    private static final int PAGE_ICON_SLOT = 28;
    private static final int BACK_SLOT = 45;
    private static final int CLOSE_SLOT = 49;
    private static final int PREVIOUS_SLOT = 17;
    private static final int NEXT_SLOT = 35;
    private static final List<Integer> PANE_SLOTS = List.of(12, 13, 14, 21, 23, 30, 31, 32);
    private static final List<Integer> CATEGORY_SLOTS = List.of(15, 16, 24, 25, 33, 34, 42);
    private static final List<Integer> LIST_SLOTS = List.of(12, 13, 14, 15, 16, 21, 22, 23, 24, 25, 30, 31, 32, 33, 34);

    private final Map<ItemType, InstantBuyOffer> bazaarOffers = new ConcurrentHashMap<>();
    private final Map<ItemType, Boolean> requestedOffers = new ConcurrentHashMap<>();
    private @Nullable SkyBlockItem held;
    private HexInventories inventories;
    private boolean purchasing;

    @With
    public record State(Page page, @Nullable EnchantmentType enchantment, int gemstoneSlot, int index, Sort sort,
                        @Nullable State back) {
        private State open(Page next) {
            return new State(next, null, -1, 0, Sort.DEFAULT, this);
        }
    }

    @RequiredArgsConstructor
    private enum Category {
        ENCHANTMENTS(Page.ENCHANTMENTS, 0, """
                <a>Enchantments
                <7>This special <a>Enchantment Table
                <7>allows you to access way more
                <7>Enchantments and gives you the
                <7>option to consume <a>Bottles of
                <a>Enchanting <7>directly!"""),
        ULTIMATE_ENCHANTMENTS(Page.ULTIMATE_ENCHANTMENTS, 0, """
                <a>Ultimate Enchantments
                <7>Allows you to apply <d><l>Ultimate
                <d><l>Enchantments</l> <7>and gives you the
                <7>option to consume <a>Bottles of
                <a>Enchanting <7>directly!"""),
        BOOKS(Page.BOOKS, 20, """
                <a>Books
                <7>Knowledge is <6>power<7>! Apply
                <7>special books to your item to
                <7>upgrade it!"""),
        MODIFIERS(Page.MODIFIERS, 20, """
                <a>Modifiers
                <7>Apply miscellaneous item
                <7>modifiers like the
                <6>Recombobulator 3000<7>,
                <5>Wither Scrolls<7>, and <c>Master
                <c>Stars<7>!"""),
        REFORGES(Page.REFORGES, 0, """
                <a>Reforges
                <7>Apply <a>Reforges <7>to your item
                <7>with <a>Reforge Stones <7>or by
                <7>rolling a <b>random <7>reforge."""),
        ITEM_UPGRADES(Page.ITEM_UPGRADES, 25, """
                <a>Item Upgrades
                <7>Upgrade items using materials and
                <d>Essence <7>to improve their stats!"""),
        GEMSTONES(Page.GEMSTONES, 25, """
                <a>Gemstones
                <7>Apply <d>Gemstones <7>to the slots of
                <7>your item!""");

        private final Page page;
        private final int requiredCarpentry;
        private final String text;

        private ItemStack.Builder icon(SkyBlockPlayer player) {
            return switch (this) {
                case ENCHANTMENTS -> ItemStack.builder(Material.ENCHANTING_TABLE);
                case ULTIMATE_ENCHANTMENTS -> ItemStack.builder(Material.WRITABLE_BOOK);
                case BOOKS -> ItemStack.builder(Material.BOOK);
                case MODIFIERS -> itemIcon(player, ItemType.RECOMBOBULATOR_3000);
                case REFORGES -> itemIcon(player, ItemType.LUXURIOUS_SPOOL);
                case ITEM_UPGRADES -> itemIcon(player, ItemType.DRAGON_ESSENCE);
                case GEMSTONES -> itemIcon(player, ItemType.PERFECT_RUBY_GEM);
            };
        }

        private static ItemStack.Builder itemIcon(SkyBlockPlayer player, ItemType type) {
            return PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(type).getItemStack());
        }
    }

    @RequiredArgsConstructor
    public enum Page {
        MAIN("The Hex", "The Hex", null, ""),
        ENCHANTMENTS("The Hex ➜ Enchant Item", "Enchant Item", Material.ENCHANTING_TABLE, """
                <a>Enchant Item
                <7>Add and remove enchantments from
                <7>the item in the slot above!"""),
        ULTIMATE_ENCHANTMENTS(ENCHANTMENTS.title, ENCHANTMENTS.shortTitle, ENCHANTMENTS.icon, ENCHANTMENTS.text),
        BOOKS("The Hex ➜ Books", "Books", Material.ANVIL, """
                <a>Apply Books
                <7>Knowledge is <6>power<7>! Apply
                <7>special books to your item to
                <7>upgrade it!"""),
        MODIFIERS("The Hex ➜ Modifiers", "Modifiers", Material.ANVIL, """
                <a>Apply Modifiers
                <7>Apply miscellaneous item
                <7>modifiers like the
                <6>Recombobulator 3000<7>,
                <5>Wither Scrolls<7>, and <c>Master
                <c>Stars<7>!"""),
        REFORGES("The Hex ➜ Reforges", "Reforges", Material.ANVIL, """
                <a>Apply Reforges
                <7>Apply <a>Reforges <7>to your item
                <7>with <a>Reforge Stones <7>or by
                <7>rolling a <b>random <7>reforge."""),
        ITEM_UPGRADES("The Hex ➜ Item Upgrades", "Item Upgrades", Material.ANVIL, """
                <a>Item Upgrades
                <7>Upgrade items using materials and
                <d>Essence <7>to improve their stats!"""),
        GEMSTONES("The Hex ➜ Gemstones", "Gemstones", Material.ANVIL, """
                <a>Apply Gemstones
                <7>Apply <d>Gemstones <7>to the slots of
                <7>your item!"""),
        BOTTLES("Bottles of Enchanting", "Bottles of Enchanting", Material.ENCHANTING_TABLE, """
                <a>Consume Experience Bottles
                <7>Consume <3>Experience Bottles
                <7>from your inventories directly
                <7>or purchase them from the
                <6>Bazaar <7>to increase your exp
                <7>level.""");

        private final String title;
        private final String shortTitle;
        private final @Nullable Material icon;
        private final String text;
    }

    @Getter
    @RequiredArgsConstructor
    public enum Sort {
        DEFAULT("Default"),
        MISSING_FIRST("Missing Enchantments First"),
        A_TO_Z("A to Z"),
        Z_TO_A("Z to A");

        private final String displayName;

        private Sort next() {
            return values()[(ordinal() + 1) % values().length];
        }

        private List<EnchantmentType> apply(List<EnchantmentType> enchantments, SkyBlockItem item) {
            return switch (this) {
                case DEFAULT -> enchantments;
                case MISSING_FIRST -> enchantments.stream()
                        .sorted(Comparator.comparing(item.getAttributeHandler()::hasEnchantment)).toList();
                case A_TO_Z -> enchantments.stream().sorted(Comparator.comparing(EnchantmentType::getName)).toList();
                case Z_TO_A -> enchantments.stream().sorted(Comparator.comparing(EnchantmentType::getName).reversed()).toList();
            };
        }
    }

    /** What the cost section of an offer ends with, and whether a click applies it or buys the missing items first. */
    private record Affordability(Text message, boolean affordable, Map<ItemType, Integer> missing, @Nullable Double bazaarPrice) {
    }

    @Override
    public State initialState() {
        return new State(Page.MAIN, null, -1, 0, Sort.DEFAULT, null);
    }

    @Override
    public ViewConfiguration<State> configuration() {
        return ViewConfiguration.withText((state, _) -> Text.literal(state.page().title), InventoryType.CHEST_6_ROW);
    }

    @Override
    public void layout(ViewLayout<State> layout, State state, ViewContext ctx) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        Components.fill(layout);
        Components.close(layout, CLOSE_SLOT);
        if (state.page() == Page.MAIN || held == null) {
            layoutMain(layout, player);
            return;
        }

        inventories = new HexInventories(player);
        SkyBlockItem item = held;
        layout.slot(PAGE_ITEM_SLOT, (_, _) -> PlayerItemUpdater.playerUpdate(player, item.getItemStack()));
        layout.slot(PAGE_ICON_SLOT, ItemStacks.item(state.page().icon, state.page().text));
        layout.slot(BACK_SLOT, ItemStacks.lore(ItemStacks.named(Material.ARROW, "<a>Go Back"),
                "<7>To {}", state.back().page().shortTitle), press((_, context) -> open(context, state.back())));

        switch (state.page()) {
            case ENCHANTMENTS, ULTIMATE_ENCHANTMENTS -> layoutEnchantments(layout, state, player, item);
            case BOOKS -> layoutCombinations(layout, state, player, item, combination ->
                    !combination.isReforgeStone() && combination.isBook());
            case MODIFIERS -> layoutCombinations(layout, state, player, item, combination ->
                    !combination.isReforgeStone() && !combination.isBook());
            case REFORGES -> {
                layoutCombinations(layout, state, player, item, Combination::isReforgeStone);
                layoutOffer(layout, 48, player, HexOffers.randomReforge(item));
            }
            case ITEM_UPGRADES -> {
                HexOffer star = HexOffers.nextStar(player, item);
                if (star != null) layoutOffer(layout, 23, player, star);
            }
            case GEMSTONES -> layoutGemstones(layout, state, player, item);
            case BOTTLES -> {
                List<Integer> slots = List.of(21, 22, 24, 25);
                for (int i = 0; i < slots.size(); i++) {
                    layoutOffer(layout, slots.get(i), player,
                            HexOffers.experienceBottle(player, GUIExperienceBottles.BOTTLES.get(i)));
                }
            }
            case MAIN -> throw new IllegalStateException();
        }
    }

    private void layoutMain(ViewLayout<State> layout, SkyBlockPlayer player) {
        SkyBlockItem item = held;
        layout.slot(MAIN_ITEM_SLOT, (_, _) -> item == null ? ItemStack.builder(Material.AIR)
                : PlayerItemUpdater.playerUpdate(player, item.getItemStack()), this::clickItemSlot);
        if (item == null) {
            layout.slots(PANE_SLOTS, (_, _) -> ItemStacks.item(Material.GRAY_STAINED_GLASS_PANE, """
                    <d><k>Give your life to The Hex!
                    <7>Upgrade an item with a variety
                    <7>of bells and whistles, all in
                    <7>one place!

                    <8>The Hex - Your one-stop shop
                    <8>for personal refinement!
                    <d><k>Give your life to The Hex!"""));
            return;
        }

        Map<Category, List<Text>> categories = item.getAmount() == 1 ? categories(player, item) : Map.of();
        if (categories.isEmpty()) {
            layout.slots(PANE_SLOTS, (_, _) -> ItemStacks.item(Material.RED_STAINED_GLASS_PANE, """
                    <c>The Hex is displeased!
                    <7>You cannot modify this item!"""));
            return;
        }

        Text chant = Text.of("<d><k>Give your {} to The Hex!", item.hasComponent(AccessoryComponent.class) ? "time" : "mind");
        List<Text> overview = new ArrayList<>(List.of(
                Text.of("<7>Upgrade your {}", item.getDisplayNameText()),
                Text.of("<7>with a variety of bells and"),
                Text.of("<7>whistles, all in one place!"),
                Text.empty()));
        categories.values().forEach(summary -> {
            overview.addAll(summary);
            overview.add(Text.empty());
        });
        overview.add(Text.of("<8>The Hex - Your one-stop shop"));
        overview.add(Text.of("<8>for personal refinement!"));
        overview.add(chant);
        layout.slots(PANE_SLOTS, (_, _) -> ItemStacks.item(Material.PURPLE_STAINED_GLASS_PANE, chant, overview));

        int position = 0;
        for (Category category : Category.values()) {
            if (!categories.containsKey(category)) continue;
            boolean unlocked = player.getSkills().getCurrentLevel(SkillCategories.CARPENTRY) >= category.requiredCarpentry;
            layout.slot(CATEGORY_SLOTS.get(position++), (_, _) -> {
                ItemStack.Builder text = ItemStacks.item(Material.STONE, category.text);
                List<Text> lore = new ArrayList<>(ItemStacks.loreText(text));
                lore.add(Text.empty());
                lore.addAll(categories.get(category));
                lore.add(Text.empty());
                lore.add(unlocked ? Text.of("<e>Click to view!")
                        : Text.of("<4>❣ <c>Requires <a>Carpentry Skill {}<c>.", category.requiredCarpentry));
                return ItemStacks.lore(ItemStacks.name(category.icon(player), ItemStacks.nameText(text)), lore);
            }, press((click, context) -> {
                if (unlocked) open(context, click.state().open(category.page));
            }));
        }
    }

    /** The categories that apply to an item, each with its lines in the overview. */
    private static Map<Category, List<Text>> categories(SkyBlockPlayer player, SkyBlockItem item) {
        Map<Category, List<Text>> categories = new EnumMap<>(Category.class);
        List<EnchantmentType> enchantments = HexOffers.enchantments(item, false);
        if (!enchantments.isEmpty()) {
            int applied = (int) enchantments.stream().filter(item.getAttributeHandler()::hasEnchantment).count();
            categories.put(Category.ENCHANTMENTS,
                    List.of(HexOffers.progress(Text.of("<7>Enchantments"), applied, enchantments.size())));
        }
        List<EnchantmentType> ultimates = HexOffers.enchantments(item, true);
        if (!ultimates.isEmpty()) {
            boolean applied = ultimates.stream().anyMatch(item.getAttributeHandler()::hasEnchantment);
            categories.put(Category.ULTIMATE_ENCHANTMENTS,
                    List.of(HexOffers.progress(Text.of("<7>Ultimate Enchantments"), applied ? 1 : 0, 1)));
        }

        for (Combination combination : HexOffers.combinations(player, item)) {
            if (combination.isReforgeStone()) continue;
            categories.computeIfAbsent(combination.isBook() ? Category.BOOKS : Category.MODIFIERS, _ -> new ArrayList<>())
                    .add(HexOffers.summary(item, combination));
        }
        if (HexOffers.canReforge(item)) {
            categories.put(Category.REFORGES,
                    List.of(HexOffers.mark(Text.of("<7>Reforge"), item.getAttributeHandler().getReforge() != null)));
        }
        int stars = HexOffers.maximumStars(item);
        if (stars > 0) {
            categories.put(Category.ITEM_UPGRADES, List.of(HexOffers.progress(
                    Text.of("<7>Upgrade Stars"), item.getAttributeHandler().getUpgradeLevel(), stars)));
        }
        int gemstoneSlots = GemstoneSlots.of(item).size();
        if (gemstoneSlots > 0) {
            int applied = (int) IntStream.range(0, gemstoneSlots)
                    .filter(slot -> GemstoneSlots.getGem(item, slot) != null).count();
            categories.put(Category.GEMSTONES, List.of(HexOffers.progress(Text.of("<7>Gemstones"), applied, gemstoneSlots)));
        }
        return categories;
    }

    private void layoutEnchantments(ViewLayout<State> layout, State state, SkyBlockPlayer player, SkyBlockItem item) {
        layout.slot(48, ItemStacks.item(Material.BOOKSHELF, """
                <d>Bookshelf Power
                <7>Stronger enchantments require
                <7>more Bookshelf Power, which can
                <7>be increased by placing
                <7>bookshelves nearby.

                <7>Bookshelf Power: <d>{}""", HexOffers.BOOKSHELF_POWER));
        layout.slot(50, ItemStacks.item(Material.EXPERIENCE_BOTTLE, """
                <3>Experience Bottles
                <7>Missing experience?
                <7>Simple! Just consume the
                <3>Experience Bottles <7>from your
                <7>inventories directly or purchase
                <7>some at the current <6>Bazaar
                <7>price!

                <e>Click to view!"""), press((click, context) -> open(context, click.state().open(Page.BOTTLES))));

        if (state.enchantment() != null) {
            List<Integer> levels = HexOffers.levels(player, state.enchantment());
            List<Integer> slots = LIST_SLOTS.subList(5, LIST_SLOTS.size());
            for (int i = 0; i < Math.min(levels.size(), slots.size()); i++) {
                layoutOffer(layout, slots.get(i), player,
                        HexOffers.enchantment(player, item, state.enchantment(), levels.get(i)));
            }
            return;
        }

        List<Text> sorting = new ArrayList<>(List.of(Text.of("<7>Change how Enchantments are"), Text.of("<7>sorted."), Text.empty()));
        for (Sort sort : Sort.values()) {
            sorting.add(Text.of(sort == state.sort() ? "<b>▶ {}" : "<7>{}", sort.getDisplayName()));
        }
        sorting.add(Text.empty());
        sorting.add(Text.of("<e>Click to switch sort!"));
        layout.slot(51, ItemStacks.item(Material.HOPPER, Text.of("<a>Sort"), sorting),
                press((click, context) -> open(context, click.state().withSort(click.state().sort().next()).withIndex(0))));

        List<EnchantmentType> enchantments = state.sort().apply(
                HexOffers.enchantments(item, state.page() == Page.ULTIMATE_ENCHANTMENTS), item);
        layoutPage(layout, state, enchantments, LIST_SLOTS, (slot, type) -> layout.slot(slot, (_, _) -> {
            Text name = type.isUltimate() ? Text.of("<d><l>{}", type.getName()) : Text.of("<a>{}", type.getName());
            SkyBlockEnchantment present = item.getAttributeHandler().getEnchantment(type);
            List<Text> lore = new ArrayList<>(Text.of("<7><wrap:30>{}</wrap>", Text.parseLenient(
                    type.getDescription(present == null ? HexOffers.levels(player, type).getFirst() : present.level(), player))).lines());
            lore.add(Text.empty());
            lore.add(present == null ? Text.of("  <c>{} ✖", type.getName())
                    : Text.of("  <a>{} {:roman} ✔", type.getName(), present.level()));
            lore.add(Text.empty());
            Text missingLevel = HexOffers.missingEnchantingLevel(player, type);
            lore.add(missingLevel == null ? Text.of("<e>Click to view!") : missingLevel);
            return ItemStacks.item(Material.ENCHANTED_BOOK, name, lore);
        }, press((click, context) -> {
            if (HexOffers.missingEnchantingLevel(player, type) == null) {
                open(context, click.state().withEnchantment(type).withBack(click.state()));
            }
        })));
    }

    private void layoutCombinations(ViewLayout<State> layout, State state, SkyBlockPlayer player, SkyBlockItem item,
                                    Predicate<Combination> filter) {
        List<Combination> combinations = HexOffers.combinations(player, item).stream().filter(filter).toList();
        layoutPage(layout, state, combinations, offerSlots(combinations.size()),
                (slot, combination) -> layoutOffer(layout, slot, player, HexOffers.combine(player, item, combination)));
    }

    private void layoutGemstones(ViewLayout<State> layout, State state, SkyBlockPlayer player, SkyBlockItem item) {
        if (state.gemstoneSlot() >= 0) {
            layoutPage(layout, state, HexOffers.gemstones(item, state.gemstoneSlot()), LIST_SLOTS, (slot, gemstone) ->
                    layoutOffer(layout, slot, player, HexOffers.gemstone(player, gemstone, state.gemstoneSlot())));
            return;
        }

        var gemstoneSlots = GemstoneSlots.of(item);
        List<Integer> slots = offerSlots(gemstoneSlots.size());
        for (int i = 0; i < gemstoneSlots.size(); i++) {
            int index = i;
            ItemType applied = GemstoneSlots.getGem(item, index);
            if (applied != null) {
                layout.slot(slots.get(index), PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(applied).getItemStack()));
            } else if (GemstoneSlots.isUnlocked(item, index)) {
                layout.slot(slots.get(index), ItemStacks.item(gemstoneSlots.get(index).slot().getPaneColor(),
                                HexOffers.gemstoneSlotName(gemstoneSlots.get(index)),
                                List.of(Text.of("<7>This slot is empty!"), Text.empty(), Text.of("<e>Click to view!"))),
                        press((click, context) -> open(context, click.state().withGemstoneSlot(index).withIndex(0).withBack(click.state()))));
            } else {
                layoutOffer(layout, slots.get(index), player, HexOffers.unlockGemstoneSlot(item, index));
            }
        }
    }

    private static List<Integer> offerSlots(int amount) {
        return switch (amount) {
            case 1 -> List.of(23);
            case 2 -> List.of(22, 24);
            case 3 -> List.of(21, 23, 25);
            case 4 -> List.of(21, 22, 24, 25);
            case 5 -> List.of(21, 22, 23, 24, 25);
            case 6 -> List.of(22, 23, 24, 31, 32, 33);
            default -> LIST_SLOTS;
        };
    }

    private <T> void layoutPage(ViewLayout<State> layout, State state, List<T> entries, List<Integer> slots,
                                BiConsumer<Integer, T> renderer) {
        int start = state.index() * slots.size();
        for (int i = 0; i < slots.size() && start + i < entries.size(); i++) {
            renderer.accept(slots.get(i), entries.get(start + i));
        }
        if (state.index() > 0) {
            layout.slot(PREVIOUS_SLOT, ItemStacks.item(Material.ARROW, "<a>Previous Page\n<8>Page {}", state.index()),
                    press((click, context) -> open(context, click.state().withIndex(click.state().index() - 1))));
        }
        if (start + slots.size() < entries.size()) {
            layout.slot(NEXT_SLOT, ItemStacks.item(Material.ARROW, "<a>Next Page\n<8>Page {}", state.index() + 2),
                    press((click, context) -> open(context, click.state().withIndex(click.state().index() + 1))));
        }
    }

    private void layoutOffer(ViewLayout<State> layout, int slot, SkyBlockPlayer player, HexOffer offer) {
        layout.slot(slot, (_, context) -> render(player, offer, context), press((_, context) -> accept(player, offer, context)));
    }

    private ItemStack.Builder render(SkyBlockPlayer player, HexOffer offer, ViewContext ctx) {
        Affordability affordability = affordability(player, offer, inventories, ctx);
        List<Text> lore = new ArrayList<>(offer.description());
        lore.add(Text.empty());

        if (offer.levels() > 0 || !offer.requirements().isEmpty() || !offer.ingredients().isEmpty()) {
            lore.add(Text.of("<7>Cost"));
            if (offer.levels() > 0) {
                lore.add(costLine(Text.of("<3>{} Exp Levels", offer.levels()), player.getLevel() >= offer.levels()));
            }
            for (UpgradeRequirement requirement : offer.requirements()) {
                lore.add(costLine(ItemUpgrades.describe(requirement), ItemUpgrades.isMet(player, requirement)));
            }
            for (HexIngredient ingredient : offer.ingredients()) {
                lore.add(costLine(ingredient.displayName(), inventories.count(ingredient) >= ingredient.amount()));
            }
            lore.add(Text.empty());
        }
        if (affordability.bazaarPrice() != null) {
            lore.addAll(List.of(
                    Text.of("<7>Bazaar Price"),
                    Text.of("<6>{} Coins", StringUtility.commaify(affordability.bazaarPrice())),
                    Text.empty(),
                    Text.of("<8><o>You are missing some of the"),
                    Text.of("<8><o>cost, but you can buy it from"),
                    Text.of("<8><o>the Bazaar!"),
                    Text.empty()));
        }
        lore.add(affordability.message());
        return ItemStacks.lore(ItemStacks.name(offer.icon().builder(), offer.name()), lore);
    }

    private static Text costLine(Text cost, boolean met) {
        return Text.of(met ? "{} <a>✔" : "{} <c>✖", cost);
    }

    private Affordability affordability(SkyBlockPlayer player, HexOffer offer, HexInventories inventories, ViewContext ctx) {
        if (offer.blocked() != null) return refusal(offer.blocked());

        Map<ItemType, Integer> missing = new HashMap<>();
        boolean purchasable = !player.isIronman();
        for (HexIngredient ingredient : offer.ingredients()) {
            int shortage = ingredient.amount() - inventories.count(ingredient);
            if (shortage <= 0) continue;
            missing.merge(ingredient.type(), shortage, Integer::sum);
            purchasable &= ingredient.enchantment() == null && player.getBazaarConnector().isTraded(ingredient.type());
        }
        if (!missing.isEmpty() && !purchasable) {
            return refusal(Text.of("<c>You don't have that in your inventories!"));
        }

        Double price = null;
        if (!missing.isEmpty()) {
            missing.keySet().forEach(type -> requestBazaarOffer(player, type, ctx));
            if (!bazaarOffers.keySet().containsAll(missing.keySet())) return refusal(Text.of("<e>Checking..."));
            price = missing.entrySet().stream()
                    .mapToDouble(entry -> bazaarOffers.get(entry.getKey()).pricePerUnit() * entry.getValue()).sum();
            if (missing.entrySet().stream().anyMatch(entry -> bazaarOffers.get(entry.getKey()).supply() < entry.getValue())) {
                return new Affordability(Text.of("<c>Not enough supply on the Bazaar!"), false, missing, price);
            }
        }

        Text refusal = null;
        double coins = price == null ? 0 : price;
        for (UpgradeRequirement requirement : offer.requirements()) {
            if (requirement.requirementData() instanceof Integer amount) coins += amount;
            else if (!ItemUpgrades.isMet(player, requirement)) refusal = Text.of("<c>You don't have the required items!");
        }
        if (player.getCoins() < coins) refusal = Text.of("<c>You don't have enough Coins!");
        if (player.getLevel() < offer.levels()) refusal = Text.key("gui_enchantment.insufficient_levels");
        if (refusal != null) return new Affordability(refusal, false, missing, price);
        return new Affordability(Text.of(price == null ? offer.action() : "<e>Click to buy on the Bazaar!"), true, missing, price);
    }

    private static Affordability refusal(Text message) {
        return new Affordability(message, false, Map.of(), null);
    }

    private void requestBazaarOffer(SkyBlockPlayer player, ItemType type, ViewContext ctx) {
        if (requestedOffers.putIfAbsent(type, true) != null) return;
        player.getBazaarConnector().getInstantBuyOffer(type)
                .exceptionally(_ -> new InstantBuyOffer(0, 0))
                .thenAccept(offer -> player.scheduler().scheduleNextTick(() -> {
                    bazaarOffers.put(type, offer);
                    ctx.session().refresh();
                }));
    }

    private void accept(SkyBlockPlayer player, HexOffer offer, ViewContext ctx) {
        if (held == null) return;
        Affordability affordability = affordability(player, offer, new HexInventories(player), ctx);
        if (!affordability.affordable()) {
            player.sendMessage(affordability.message());
            return;
        }
        if (affordability.missing().isEmpty()) {
            applyToHeldItem(player, offer, Map.of(), ctx);
            return;
        }

        purchasing = true;
        Map<ItemType, Double> prices = new HashMap<>();
        affordability.missing().keySet().forEach(type -> prices.put(type, bazaarOffers.get(type).pricePerUnit()));
        SkyBlockItem target = held;
        player.getBazaarConnector().buyAndCollect(affordability.missing(), prices).thenAccept(bought -> {
            purchasing = false;
            affordability.missing().keySet().forEach(this::forgetBazaarOffer);
            if (held == null) {
                applyToReturnedItem(player, offer, target, bought);
                return;
            }
            applyToHeldItem(player, offer, bought, ctx);
        });
    }

    private void applyToHeldItem(SkyBlockPlayer player, HexOffer offer, Map<ItemType, Integer> bought, ViewContext ctx) {
        SkyBlockItem result = apply(player, offer, held, bought);
        if (result != null) held = result;

        State state = ctx.session(State.class).state();
        if (result != null && state.gemstoneSlot() >= 0) open(ctx, state.back());
        else ctx.session().refresh();
    }

    /** Applies an offer that is paid with the items just bought and otherwise from the player's inventories. */
    private static @Nullable SkyBlockItem apply(SkyBlockPlayer player, HexOffer offer, SkyBlockItem item, Map<ItemType, Integer> bought) {
        Map<ItemType, Integer> unused = new HashMap<>(bought);
        List<HexIngredient> remaining = new ArrayList<>();
        for (HexIngredient ingredient : offer.ingredients()) {
            int used = ingredient.enchantment() == null ? Math.min(ingredient.amount(), unused.getOrDefault(ingredient.type(), 0)) : 0;
            if (used > 0) unused.merge(ingredient.type(), -used, Integer::sum);
            if (used < ingredient.amount()) {
                remaining.add(new HexIngredient(ingredient.type(), ingredient.amount() - used, ingredient.enchantment()));
            }
        }

        HexInventories inventories = new HexInventories(player);
        SkyBlockItem result = player.getLevel() >= offer.levels()
                && ItemUpgrades.canAfford(player, offer.requirements())
                && remaining.stream().allMatch(ingredient -> inventories.count(ingredient) >= ingredient.amount())
                ? offer.application().apply(player, item) : null;
        if (result == null) {
            give(player, bought);
            return null;
        }
        remaining.forEach(inventories::take);
        give(player, unused);
        player.playSuccessSound();
        return result;
    }

    private static void give(SkyBlockPlayer player, Map<ItemType, Integer> items) {
        items.forEach((type, amount) -> {
            if (amount > 0) player.addAndUpdateItem(type, amount);
        });
    }

    /** The menu was closed while the Bazaar delivered, so the item is back in the inventory and is upgraded there. */
    private static void applyToReturnedItem(SkyBlockPlayer player, HexOffer offer, SkyBlockItem target, Map<ItemType, Integer> bought) {
        for (int slot = 0; slot < 36; slot++) {
            ItemStack stack = player.getInventory().getItemStack(slot);
            if (stack.isAir() || !isSameItem(new SkyBlockItem(stack), target)) continue;

            SkyBlockItem result = apply(player, offer, new SkyBlockItem(stack), bought);
            if (result != null) {
                player.getInventory().setItemStack(slot, PlayerItemUpdater.playerUpdate(player, result.getItemStack(), true).build());
            }
            return;
        }
        give(player, bought);
    }

    private static boolean isSameItem(SkyBlockItem returned, SkyBlockItem target) {
        String id = target.getAttributeHandler().getUniqueTrackedID();
        if (id != null) return id.equals(returned.getAttributeHandler().getUniqueTrackedID());
        returned.getAttribute("unique-tracked-id").setValue("none");
        return returned.isSimilar(target);
    }

    private void forgetBazaarOffer(ItemType type) {
        bazaarOffers.remove(type);
        requestedOffers.remove(type);
    }

    private void open(ViewContext ctx, State state) {
        List.copyOf(bazaarOffers.keySet()).forEach(this::forgetBazaarOffer);
        ctx.session(State.class).setState(state);
    }

    /** Double clicks arrive as an extra click after the two single ones; reacting to it would upgrade twice. */
    private BiConsumer<ClickContext<State>, ViewContext> press(
            BiConsumer<ClickContext<State>, ViewContext> action) {
        return (click, ctx) -> {
            if (!purchasing && (click.click() instanceof Click.Left || click.click() instanceof Click.Right)) action.accept(click, ctx);
        };
    }

    private void clickItemSlot(ClickContext<State> click, ViewContext ctx) {
        if (purchasing) return;
        SkyBlockPlayer player = (SkyBlockPlayer) click.player();
        switch (click.click()) {
            case Click.Left _, Click.Right _ -> {
                ItemStack cursor = player.getInventory().getCursorItem();
                if (!cursor.isAir() && !canHold(cursor)) return;
                ItemStack returned = held == null ? ItemStack.AIR
                        : PlayerItemUpdater.playerUpdate(player, held.getItemStack()).build();
                held = cursor.isAir() ? null : new SkyBlockItem(cursor);
                player.getInventory().setCursorItem(returned);
            }
            case Click.LeftShift _, Click.RightShift _ -> returnItem(player);
            default -> {
                return;
            }
        }
        ctx.session().refresh();
    }

    private static boolean canHold(ItemStack stack) {
        SkyBlockItem item = new SkyBlockItem(stack);
        return !item.isNA() && !item.isAir() && !stack.hasTag(Tag.Boolean("uneditable"));
    }

    private @Nullable SkyBlockItem returnItem(SkyBlockPlayer player) {
        SkyBlockItem returned = held;
        held = null;
        if (returned != null) player.addAndUpdateItem(returned);
        return returned;
    }

    @Override
    public boolean onBottomClick(ClickContext<State> click, ViewContext ctx) {
        if (click.click() instanceof Click.Double) return false;
        if (!(click.click() instanceof Click.LeftShift || click.click() instanceof Click.RightShift)) return true;

        ItemStack stack = click.player().getInventory().getItemStack(click.slot());
        if (click.state().page() == Page.MAIN && held == null && !purchasing && canHold(stack)) {
            click.player().getInventory().setItemStack(click.slot(), ItemStack.AIR);
            held = new SkyBlockItem(stack);
            ctx.session().refresh();
        }
        return false;
    }

    @Override
    public void onClose(State state, ViewContext ctx, ViewSession.CloseReason reason) {
        SkyBlockPlayer player = (SkyBlockPlayer) ctx.player();
        if (returnItem(player) != null && purchasing) player.sendMessage("<c>Trying to pull a fast one, eh?!");
    }
}
