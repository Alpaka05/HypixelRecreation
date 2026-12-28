package net.swofty.type.skyblockgeneric.hex;

import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeGemData;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.gems.Gemstone;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIAnvil;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIEnchantmentTable;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIReforge;
import net.swofty.type.skyblockgeneric.gui.inventories.experiments.GUIExperienceBottles;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AnvilCombinableComponent;
import net.swofty.type.skyblockgeneric.item.components.ArmorDyeComponent;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent;
import net.swofty.type.skyblockgeneric.item.components.HotPotatoableComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgableComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.ItemRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.RequirementType;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemUpgrades;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

/** Reads from the item, enchantment, reforge and gemstone registries what The Hex can do to an item. */
public final class HexOffers {
    public static final int BOOKSHELF_POWER = 32;
    private static final Set<String> BOOKS_LISTED_AS_MODIFIERS = Set.of("JALAPENO_BOOK");

    private static List<SkyBlockItem> combinables;

    private HexOffers() {
    }

    private static synchronized List<SkyBlockItem> combinables() {
        if (combinables == null) {
            combinables = ConfigurableSkyBlockItem.getIDs().stream()
                    .map(ItemType::get)
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(SkyBlockItem::new)
                    .filter(item -> item.hasComponent(AnvilCombinableComponent.class) && !item.hasComponent(ArmorDyeComponent.class))
                    .sorted(Comparator.comparing(SkyBlockItem::getItemType))
                    .toList();
        }
        return combinables;
    }

    /** An anvil upgrade that fits the item, already used up or not. */
    public record Combination(SkyBlockItem sacrifice, boolean applied) {
        public boolean isReforgeStone() {
            return sacrifice.hasComponent(ReforgeStoneComponent.class);
        }

        public boolean isBook() {
            return sacrifice.getMaterial() == Material.BOOK
                    && !BOOKS_LISTED_AS_MODIFIERS.contains(sacrifice.getItemType().name());
        }
    }

    public static List<Combination> combinations(SkyBlockPlayer player, SkyBlockItem item) {
        if (item.getItemType() == null) return List.of();
        SkyBlockItem pristine = new SkyBlockItem(item.getItemType());
        List<Combination> combinations = new ArrayList<>();
        for (SkyBlockItem sacrifice : combinables()) {
            if (sacrifice.hasComponent(ReforgeStoneComponent.class) && !canReforge(item)) continue;
            AnvilCombinableComponent component = sacrifice.getComponent(AnvilCombinableComponent.class);
            boolean applicable = component.canApply(player, item, sacrifice);
            if (!applicable && !component.canApply(player, pristine, sacrifice)) continue;

            boolean applied = isPotatoBookOf(item, sacrifice) ? !applicable : changesNothing(component, item, sacrifice);
            if (applicable || applied) combinations.add(new Combination(sacrifice, applied));
        }
        return combinations;
    }

    private static boolean changesNothing(AnvilCombinableComponent component, SkyBlockItem item, SkyBlockItem sacrifice) {
        SkyBlockItem result = new SkyBlockItem(item.getItemStack());
        component.apply(result, sacrifice);
        return result.isSimilar(new SkyBlockItem(item.getItemStack()));
    }

    private static boolean isPotatoBookOf(SkyBlockItem item, SkyBlockItem book) {
        return item.hasComponent(HotPotatoableComponent.class)
                && item.getComponent(HotPotatoableComponent.class).canApply(book.getItemType());
    }

    /** How the main menu sums up an anvil upgrade: a counter for potato books, a mark for everything else. */
    public static Text summary(SkyBlockItem item, Combination combination) {
        Text name = combination.sacrifice().getDisplayNameText();
        if (isPotatoBookOf(item, combination.sacrifice())) {
            ItemType book = combination.sacrifice().getItemType();
            return progress(name, item.getAttributeHandler().getHotPotatoBookData().getAmount(book),
                    item.getComponent(HotPotatoableComponent.class).getMax(book));
        }
        return mark(name, combination.applied());
    }

    public static Text progress(Text name, int current, int maximum) {
        return Text.of("  {} <e>{}<7>/<a>{}", name, current, maximum);
    }

    public static Text mark(Text name, boolean applied) {
        return Text.of(applied ? "  {} <a>✔" : "  {} <c>✖", name);
    }

    public static HexOffer combine(SkyBlockPlayer player, SkyBlockItem item, Combination combination) {
        SkyBlockItem sacrifice = combination.sacrifice();
        HexOffer.HexOfferBuilder offer = itemOffer(player, sacrifice)
                .levels(sacrifice.getComponent(AnvilCombinableComponent.class).applyCostLevels(item, sacrifice, player))
                .ingredient(new HexIngredient(sacrifice.getItemType(), 1))
                .action("<e>Click to apply!")
                .blocked(combination.applied() ? Text.of("<a>Already applied!") : null)
                .application((applicant, target) -> GUIAnvil.combine(applicant, target, sacrifice));
        if (combination.isReforgeStone()) {
            int coins = sacrifice.getComponent(ReforgeStoneComponent.class).getApplicationCosts()
                    .getOrDefault(item.getAttributeHandler().getRarity(), 0);
            if (coins > 0) offer.requirement(new UpgradeRequirement(RequirementType.COINS, coins));
        }
        return offer.build();
    }

    public static boolean canReforge(SkyBlockItem item) {
        return item.hasComponent(ReforgableComponent.class) && item.getAttributeHandler().getRarity().isCanReforge();
    }

    public static HexOffer randomReforge(SkyBlockItem item) {
        return HexOffer.builder()
                .icon(ItemStack.of(Material.ANVIL))
                .name(Text.of("<a>Random Basic Reforge"))
                .description(List.of(
                        Text.of("<7>Apply a random, basic Reforge to"),
                        Text.of("<7>the item, like in the Blacksmith"),
                        Text.of("<7>anvil!")))
                .requirement(new UpgradeRequirement(RequirementType.COINS, GUIReforge.reforgeCost(item)))
                .action("<e>Click to reforge!")
                .application((player, target) -> {
                    SkyBlockItem result = new SkyBlockItem(target.getItemStack());
                    return GUIReforge.reforge(player, result) ? result : null;
                })
                .build();
    }

    public static List<EnchantmentType> enchantments(SkyBlockItem item, boolean ultimate) {
        if (!item.hasComponent(EnchantableComponent.class)) return List.of();
        var groups = item.getComponent(EnchantableComponent.class).getEnchantItemGroups();
        return Arrays.stream(EnchantmentType.values())
                .filter(type -> type.getEnch().isUltimate() == ultimate)
                .filter(type -> type.getEnch().getGroups().stream().anyMatch(groups::contains))
                .toList();
    }

    public static List<Integer> levels(SkyBlockPlayer player, EnchantmentType type) {
        Set<Integer> levels = new TreeSet<>(type.getEnch().getLevelsToApply(player).levelsFromTableToApply().keySet());
        EnchFromTable table = type.getEnchFromTable();
        if (table != null) levels.addAll(table.getLevelsFromTableToApply(player).levelsFromTableToApply().keySet());
        return List.copyOf(levels);
    }

    /** Adds one level of an enchantment, from the table where it offers it and from an Enchanted Book otherwise. */
    public static HexOffer enchantment(SkyBlockPlayer player, SkyBlockItem item, EnchantmentType type, int level) {
        SkyBlockEnchantment present = item.getAttributeHandler().getEnchantment(type);
        int presentLevel = present == null ? 0 : present.level();
        SkyBlockEnchantment added = new SkyBlockEnchantment(type, level);

        List<Text> description = new ArrayList<>(Text.of("<7><wrap:30>{}</wrap>",
                Text.parseLenient(type.getDescription(level, player))).lines());
        if (presentLevel == level) {
            description.add(Text.empty());
            description.add(Text.key("gui_enchantment.already_present.1"));
            description.add(Text.key("gui_enchantment.already_present.2"));
        } else if (type.getEnch() instanceof ConflictingEnch conflicting) {
            conflicting.getConflictingEnchantments().stream()
                    .filter(item.getAttributeHandler()::hasEnchantment)
                    .forEach(other -> description.add(Text.key("gui_enchantment.warning_remove_conflicting", other.getName())));
        }

        HexOffer.HexOfferBuilder offer = HexOffer.builder()
                .icon(ItemStack.of(presentLevel > level ? Material.GRAY_DYE : Material.ENCHANTED_BOOK))
                .name(Text.of("<9>{} {:roman}", type.getName(), level))
                .description(description)
                .action(presentLevel == level ? "<e>Click to remove!" : "<e>Click to enchant!")
                .blocked(presentLevel > level ? Text.key("gui_enchantment.higher_level_present") : null);

        EnchFromTable table = type.getEnchFromTable();
        if (table != null && table.getRequiredBookshelfPower() <= BOOKSHELF_POWER
                && table.getLevelsFromTableToApply(player).levelsFromTableToApply().containsKey(level)) {
            return offer.levels(table.getLevelsFromTableToApply(player).get(level))
                    .application((enchanter, target) -> {
                        SkyBlockItem result = new SkyBlockItem(target.getItemStack());
                        return GUIEnchantmentTable.enchant(enchanter, result, type, level) ? result : null;
                    }).build();
        }

        int levels = type.getApplyCost(level, player);
        if (presentLevel == level) {
            return offer.levels(levels).application((enchanter, target) -> {
                SkyBlockItem result = new SkyBlockItem(target.getItemStack());
                result.getAttributeHandler().removeEnchantment(type);
                enchanter.removeLevels(levels);
                return result;
            }).build();
        }

        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(added);
        return offer.levels(levels)
                .ingredient(new HexIngredient(ItemType.ENCHANTED_BOOK, 1, added))
                .application((enchanter, target) -> {
                    SkyBlockItem result = GUIAnvil.combine(enchanter, target, book);
                    if (result != null) GUIEnchantmentTable.removeConflicting(result, type);
                    return result;
                }).build();
    }

    public static int maximumStars(SkyBlockItem item) {
        return !item.hasComponent(UpgradesComponent.class) ? 0 : item.getComponent(UpgradesComponent.class).getLevels()
                .stream().mapToInt(UpgradesComponent.UpgradeLevel::level).max().orElse(0);
    }

    /** The next star of an item. Prestiging is left to the blacksmiths. */
    public static @Nullable HexOffer nextStar(SkyBlockPlayer player, SkyBlockItem item) {
        ItemUpgrades.NextUpgrade next = ItemUpgrades.next(item);
        if (next == null || next.prestige()) return null;

        List<UpgradeRequirement> charges = next.requirements().stream()
                .filter(requirement -> !(requirement.requirementData() instanceof ItemRequirement)).toList();
        HexOffer.HexOfferBuilder offer = HexOffer.builder()
                .icon(PlayerItemUpdater.playerUpdate(player, next.result().getItemStack()).build())
                .name(Text.of("<a>Upgrade Item"))
                .description(List.of(Text.of("<7>Upgrades your item to:"), next.result().getDisplayNameText()))
                .requirements(charges)
                .action("<e>Click to upgrade!")
                .application((payer, target) -> {
                    ItemUpgrades.NextUpgrade upgrade = ItemUpgrades.next(target);
                    return upgrade != null && ItemUpgrades.pay(payer, charges) ? upgrade.result() : null;
                });
        next.requirements().forEach(requirement -> {
            if (requirement.requirementData() instanceof ItemRequirement(ItemType type, int amount)) {
                offer.ingredient(new HexIngredient(type, amount));
            }
        });
        return offer.build();
    }

    public static List<GemstoneComponent.GemstoneSlot> gemstoneSlots(SkyBlockItem item) {
        return item.hasComponent(GemstoneComponent.class) ? item.getComponent(GemstoneComponent.class).getSlots() : List.of();
    }

    public static boolean isGemstoneSlotUnlocked(SkyBlockItem item, int index) {
        GemstoneComponent.GemstoneSlot slot = gemstoneSlots(item).get(index);
        return slot.unlockPrice() == 0 && slot.itemRequirements().isEmpty()
                || item.getAttributeHandler().getGemData().isSlotUnlocked(index);
    }

    public static @Nullable ItemType appliedGemstone(SkyBlockItem item, int index) {
        ItemAttributeGemData.GemData.GemSlots gem = item.getAttributeHandler().getGemData().getGem(index);
        return gem == null ? null : gem.filledWith;
    }

    public static Text gemstoneSlotName(GemstoneComponent.GemstoneSlot slot) {
        return Text.of("<color:{}>{} {} Gemstone Slot", slot.slot().getColor(), slot.slot().getSymbol(), slot.slot().getName());
    }

    public static HexOffer unlockGemstoneSlot(SkyBlockItem item, int index) {
        GemstoneComponent.GemstoneSlot slot = gemstoneSlots(item).get(index);
        List<UpgradeRequirement> coins = slot.unlockPrice() == 0 ? List.of()
                : List.of(new UpgradeRequirement(RequirementType.COINS, slot.unlockPrice()));
        return HexOffer.builder()
                .icon(ItemStack.of(slot.slot().getPaneColor()))
                .name(gemstoneSlotName(slot))
                .description(List.of(Text.of("<7>This slot is locked!")))
                .ingredients(slot.itemRequirements().stream()
                        .map(requirement -> new HexIngredient(requirement.itemId(), requirement.amount())).toList())
                .requirements(coins)
                .action("<e>Click to unlock!")
                .application((player, target) -> {
                    if (!ItemUpgrades.pay(player, coins)) return null;
                    SkyBlockItem result = new SkyBlockItem(target.getItemStack());
                    result.getAttributeHandler().getGemData().unlockSlot(index);
                    return result;
                })
                .build();
    }

    public static List<ItemType> gemstones(SkyBlockItem item, int index) {
        return gemstoneSlots(item).get(index).slot().getValidGemstones().stream()
                .map(Gemstone::getItem).flatMap(List::stream).toList();
    }

    public static HexOffer gemstone(SkyBlockPlayer player, ItemType gemstone, int index) {
        return itemOffer(player, new SkyBlockItem(gemstone))
                .ingredient(new HexIngredient(gemstone, 1))
                .action("<e>Click to apply!")
                .application((_, target) -> {
                    if (appliedGemstone(target, index) != null) return null;
                    SkyBlockItem result = new SkyBlockItem(target.getItemStack());
                    ItemAttributeGemData.GemData gems = result.getAttributeHandler().getGemData();
                    gems.unlockSlot(index);
                    gems.getGem(index).setFilledWith(gemstone);
                    return result;
                })
                .build();
    }

    public static HexOffer experienceBottle(SkyBlockPlayer player, GUIExperienceBottles.Bottle bottle) {
        long experience = GUIExperienceBottles.experienceFrom(bottle, new SkyBlockItem(bottle.itemType()), player);
        return HexOffer.builder()
                .icon(ItemStack.of(Material.EXPERIENCE_BOTTLE))
                .name(bottle.name())
                .description(List.of(
                        Text.of("<7>Grants <3>{} <7>experience", StringUtility.commaify(experience)),
                        Text.of("<7>orbs. Buying this directly will"),
                        Text.of("<7>instantly consume it!"),
                        Text.empty(),
                        Text.of("<7>Your Exp Level: <3>{}", player.getLevel()),
                        Text.of("<7>Level When Applied: <3>{}",
                                GUIExperienceBottles.levelForExperience(player.getExperience() + experience))))
                .ingredient(new HexIngredient(bottle.itemType(), 1))
                .action("<e>Click to consume!")
                .application((drinker, target) -> {
                    drinker.addExperience(experience);
                    return target;
                })
                .build();
    }

    private static HexOffer.HexOfferBuilder itemOffer(SkyBlockPlayer player, SkyBlockItem item) {
        ItemStack icon = PlayerItemUpdater.playerUpdate(player, item.getItemStack()).build();
        return HexOffer.builder().icon(icon).name(ItemStacks.nameText(icon)).description(description(ItemStacks.loreText(icon)));
    }

    /** The lore without "Combinable in Anvil" on top and the rarity at the bottom. */
    private static List<Text> description(List<Text> lore) {
        int start = 0;
        int end = Math.max(0, lore.size() - 1);
        if (end > 0 && lore.getFirst().plain().startsWith("Combinable in Anvil")) start++;
        while (start < end && lore.get(start).plain().isBlank()) start++;
        while (end > start && lore.get(end - 1).plain().isBlank()) end--;
        return List.copyOf(lore.subList(start, end));
    }
}
