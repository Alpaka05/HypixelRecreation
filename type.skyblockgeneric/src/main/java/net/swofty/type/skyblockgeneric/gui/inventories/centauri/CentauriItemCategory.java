package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.Getter;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.reforge.ReforgeType;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.components.*;
import net.swofty.type.skyblockgeneric.museum.MuseumableItemCategory;
import net.swofty.type.skyblockgeneric.slayer.SlayerRegistry;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * An item belongs to the first category in declaration order that recognises it. Every category from
 * {@link #DUNGEON} on cuts across those and only marks an item additionally.
 */
@Getter
public enum CentauriItemCategory {
    ACCESSORIES("Accessories", Material.GOLD_INGOT, _ -> false, AccessoryComponent.class),
    ARMOR("Armor", Material.DIAMOND_CHESTPLATE, item -> isReforgedAs(item, ReforgeType.ARMOR) || isMuseumArmor(item)
            || idContainsWord(item, "HELMET", "CHESTPLATE", "LEGGINGS", "BOOTS"), ArmorComponent.class),
    EQUIPMENT("Equipment", Material.LEATHER_HORSE_ARMOR, item -> isReforgedAs(item, ReforgeType.EQUIPMENT)),
    SWORDS("Swords", Material.DIAMOND_SWORD, item -> isMeleeWeapon(item) && !isSpecialWeapon(item)),
    BOWS("Bows", Material.BOW, item -> isReforgedAs(item, ReforgeType.BOWS), BowComponent.class, ShortBowComponent.class),
    OTHER_WEAPONS("Wands & Other Weapons", Material.BLAZE_ROD, item -> isMeleeWeapon(item) || idContainsWord(item, "WAND_OF"),
            ArrowComponent.class),
    TOOLS("Tools", Material.GOLDEN_PICKAXE, item -> isReforgedAs(item,
            ReforgeType.PICKAXES, ReforgeType.AXES, ReforgeType.HOES, ReforgeType.VACUUMS)
            || idContainsWord(item, "PICKAXE", "DRILL", "AXE", "HOE", "SHOVEL"),
            PickaxeComponent.class, DrillComponent.class, AxeComponent.class, HoeComponent.class, ShovelComponent.class),
    FISHING("Fishing", Material.FISHING_ROD, item -> isReforgedAs(item, ReforgeType.FISHING_RODS)
            || hasRarityLabel(item, "TROPHY FISH"),
            FishingRodComponent.class, FishingRodMetadataComponent.class, FishingRodPartComponent.class,
            FishingBaitComponent.class, FishingShipPartComponent.class),
    PETS("Pets", Material.BONE, _ -> false,
            PetComponent.class, PetItemComponent.class, PetSkinComponent.class, KatComponent.class),
    ENCHANTED_BOOKS("Enchanted Books", Material.ENCHANTED_BOOK, item -> item.getMaterial() == Material.ENCHANTED_BOOK),
    REFORGE_STONES("Reforge Stones", Material.ANVIL, item -> hasRarityLabel(item, "REFORGE STONE"),
            ReforgeStoneComponent.class),
    GEMSTONES("Gemstones", Material.AMETHYST_SHARD, _ -> false, GemstoneImplComponent.class),
    UPGRADE_ITEMS("Upgrade Items", Material.NETHER_STAR,
            item -> item.hasComponent(AnvilCombinableComponent.class) && !item.hasComponent(ArmorDyeComponent.class)
                    || idContainsWord(item, "RECOMBOBULATOR", "ENRICHMENT", "MASTER_STAR"),
            PowerStoneComponent.class),
    CONSUMABLES("Potions & Consumables", Material.POTION, CentauriItemCategory::isConsumable,
            PotionDataComponent.class, ExperienceBottleComponent.class, MetaphysicalSerumComponent.class),
    MINIONS("Minions", Material.ARMOR_STAND, item -> item.hasComponent(MinionFuelComponent.class) && !isCollectionItem(item),
            MinionComponent.class, MinionUpgradeComponent.class, MinionShippingComponent.class, MinionSkinComponent.class),
    ATTRIBUTE_SHARDS("Attribute Shards", Material.PRISMARINE_SHARD, _ -> false, AttributeShardComponent.class),
    COSMETICS("Dyes, Runes & Decorations", Material.MAGENTA_DYE, _ -> false,
            ArmorDyeComponent.class, RuneComponent.class, DecorationHeadComponent.class),
    MISCELLANEOUS("Miscellaneous", Material.COMPASS, item -> item.getItemType() == null && item.getMaterial().block() == null,
            SackComponent.class, BackpackComponent.class, AbiphoneComponent.class, TravelScrollComponent.class,
            ServerOrbComponent.class, PlaceEventComponent.class, AbilityComponent.class, InteractableComponent.class,
            NewYearCakeComponent.class, RegionSelectorComponent.class, BlockDataToolComponent.class),
    MATERIALS("Materials", Material.STRING, _ -> false),
    BLOCKS("Blocks", Material.GRASS_BLOCK, CentauriItemCategory::isPlainBlock, PlaceableComponent.class),
    DUNGEON("Dungeon Items", Material.WITHER_SKELETON_SKULL, item -> hasRarityLabel(item, "DUNGEON")
            || requires(item, ItemRequirementsComponent.Type.DUNGEON_SKILL, ItemRequirementsComponent.Type.DUNGEON_TIER)),
    SLAYER("Slayer Items", Material.ROTTEN_FLESH, item -> requires(item, ItemRequirementsComponent.Type.SLAYER)
            || SlayerRegistry.recipeUnlock(item.getItemType()) != null || isSlayerDrop(item.getItemType()));

    private final String displayName;
    private final Material icon;
    private final Predicate<SkyBlockItem> rule;
    private final List<Class<? extends SkyBlockItemComponent>> components;

    @SafeVarargs
    CentauriItemCategory(String displayName, Material icon, Predicate<SkyBlockItem> rule,
                         Class<? extends SkyBlockItemComponent>... components) {
        this.displayName = displayName;
        this.icon = icon;
        this.rule = rule;
        this.components = List.of(components);
    }

    public static CentauriItemCategory of(SkyBlockItem item) {
        return Arrays.stream(values())
                .filter(category -> !category.isAdditional() && category.matches(item))
                .findFirst().orElse(MATERIALS);
    }

    public boolean isAdditional() {
        return compareTo(DUNGEON) >= 0;
    }

    public boolean matches(SkyBlockItem item) {
        return componentIndex(item) < components.size() || rule.test(item);
    }

    /** Position of the item's kind within the category, e.g. rods before rod parts before baits. */
    public int componentIndex(SkyBlockItem item) {
        for (int i = 0; i < components.size(); i++) {
            if (item.hasComponent(components.get(i))) return i;
        }
        return components.size();
    }

    private static boolean isReforgedAs(SkyBlockItem item, ReforgeType... types) {
        return item.hasComponent(ReforgableComponent.class)
                && List.of(types).contains(item.getComponent(ReforgableComponent.class).getReforgeType());
    }

    private static boolean isMuseumArmor(SkyBlockItem item) {
        return item.hasComponent(MuseumComponent.class)
                && item.getComponent(MuseumComponent.class).getCategory() == MuseumableItemCategory.ARMOR_SETS;
    }

    private static boolean isMeleeWeapon(SkyBlockItem item) {
        return isReforgedAs(item, ReforgeType.SWORDS) && !idContainsWord(item, "PICKAXE");
    }

    private static boolean isSpecialWeapon(SkyBlockItem item) {
        return idContainsWord(item, "WAND", "STAFF", "SCEPTRE", "GAUNTLET");
    }

    private static boolean isConsumable(SkyBlockItem item) {
        Material material = item.getMaterial();
        if (material == Material.POTION || material == Material.SPLASH_POTION || idContainsWord(item, "POTION")) return true;
        if (item.hasComponent(ExtraUnderNameComponent.class) && item.getComponent(ExtraUnderNameComponent.class)
                .getDisplays().stream().anyMatch(display -> display.endsWith("Brew"))) return true;
        return item.hasComponent(InteractableComponent.class) && material.prototype().has(DataComponents.FOOD);
    }

    private static boolean isPlainBlock(SkyBlockItem item) {
        return item.getMaterial().block() != null && !item.hasComponent(SkullHeadComponent.class)
                && item.getMaterial() != Material.PLAYER_HEAD
                && !item.hasComponent(EnchantedComponent.class) && !isCollectionItem(item);
    }

    private static boolean isCollectionItem(SkyBlockItem item) {
        return item.getItemType() != null && CollectionCategories.getCategory(item.getItemType()) != null;
    }

    private static boolean isSlayerDrop(ItemType type) {
        return SlayerRegistry.all().stream().flatMap(slayer -> slayer.drops().stream())
                .anyMatch(drop -> drop.item() == type && drop.enchantment() == null);
    }

    private static boolean requires(SkyBlockItem item, ItemRequirementsComponent.Type... types) {
        return item.hasComponent(ItemRequirementsComponent.class) && item.getComponent(ItemRequirementsComponent.class)
                .getRequirements().stream().anyMatch(requirement -> List.of(types).contains(requirement.type()));
    }

    private static boolean hasRarityLabel(SkyBlockItem item, String label) {
        return item.hasComponent(ExtraRarityComponent.class) && !item.hasComponent(AttributeShardComponent.class)
                && item.getComponent(ExtraRarityComponent.class).getExtraRarityDisplay(item).contains(label);
    }

    private static boolean idContainsWord(SkyBlockItem item, String... words) {
        String id = "_" + item.getAttributeHandler().getTypeAsString().replace("minecraft:", "").toUpperCase() + "_";
        return Arrays.stream(words).anyMatch(word -> id.contains("_" + word + "_"));
    }
}
