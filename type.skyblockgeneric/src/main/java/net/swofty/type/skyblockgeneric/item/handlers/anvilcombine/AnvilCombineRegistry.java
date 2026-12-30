package net.swofty.type.skyblockgeneric.item.handlers.anvilcombine;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeHotPotatoBookData;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.building.PortalDestination;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AnvilCombinableComponent;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.item.components.HotPotatoableComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.swofty.type.skyblockgeneric.item.components.ReforgeStoneComponent;
import net.swofty.type.skyblockgeneric.item.components.DittoDecorationComponent;
import net.swofty.type.skyblockgeneric.item.components.SackComponent;
import net.swofty.type.skyblockgeneric.item.components.TravelScrollComponent;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.skilltree.HotmAbilityService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AnvilCombineRegistry {
    private static final Map<String, AnvilCombineHandler> REGISTERED_HANDLERS = new HashMap<>();

    static {
        register("HOT_POTATO_BOOK", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> {
                    HotPotatoableComponent hotPotatoable = upgradeItem.getComponent(HotPotatoableComponent.class);
                    PotatoType potatoType = hotPotatoable.getPotatoType();

                    var type = sacrificeItem.getAttributeHandler().getPotentialType();

                    ItemAttributeHotPotatoBookData.HotPotatoBookData upgradeData = upgradeItem.getAttributeHandler().getHotPotatoBookData();
                    upgradeData.addAmount(type, 1);
                    upgradeData.setPotatoType(potatoType);
                    upgradeItem.getAttributeHandler().setHotPotatoBookData(upgradeData);
                },
                (player, upgradeItem, sacrificeItem) -> {
                    if (upgradeItem.hasComponent(HotPotatoableComponent.class)) {
                        var type = sacrificeItem.getAttributeHandler().getPotentialType();

                        HotPotatoableComponent hotPotatoable = upgradeItem.getComponent(HotPotatoableComponent.class);
                        ItemAttributeHotPotatoBookData.HotPotatoBookData upgradeData = upgradeItem.getAttributeHandler().getHotPotatoBookData();
                        return hotPotatoable.canApply(type)
                                && hotPotatoable.canApply(type, upgradeData.getTotalAmount());
                    }
                    return false;
                },
                (SkyBlockItem upgradeItem, SkyBlockItem sacrificeItem, SkyBlockPlayer player) -> 0
        ));
        register("ITEM_MODIFIER", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> modifier(sacrificeItem).applyTo(upgradeItem),
                (player, upgradeItem, sacrificeItem) -> modifier(sacrificeItem).canApplyTo(upgradeItem),
                (upgradeItem, sacrificeItem, player) -> modifier(sacrificeItem).getLevelCost()
        ));
        register("RECOMBOBULATOR", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> upgradeItem.getAttributeHandler().setRecombobulated(true),
                (player, upgradeItem, sacrificeItem) -> canRecombobulate(upgradeItem),
                (upgradeItem, sacrificeItem, player) -> 0
        ));
        register("SIL_EX", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> {
                    int level = upgradeItem.getAttributeHandler().getEnchantment(EnchantmentType.EFFICIENCY).level();
                    upgradeItem.getAttributeHandler().removeEnchantment(EnchantmentType.EFFICIENCY);
                    upgradeItem.getAttributeHandler().addEnchantment(
                            new SkyBlockEnchantment(EnchantmentType.EFFICIENCY, level + 1));
                },
                (player, upgradeItem, sacrificeItem) -> {
                    SkyBlockEnchantment efficiency = upgradeItem.getAttributeHandler().getEnchantment(EnchantmentType.EFFICIENCY);
                    return HotmAbilityService.isPickaxe(upgradeItem) && upgradeItem.getItemType() != ItemType.STONK
                            && efficiency != null && efficiency.level() >= 5 && efficiency.level() < 10;
                },
                (upgradeItem, sacrificeItem, player) -> 0
        ));
        register("GOLDEN_BOUNTY", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> {
                    upgradeItem.getAttributeHandler().removeEnchantment(EnchantmentType.SCAVENGER);
                    upgradeItem.getAttributeHandler().addEnchantment(
                            new SkyBlockEnchantment(EnchantmentType.SCAVENGER, 6));
                },
                (player, upgradeItem, sacrificeItem) -> {
                    if (upgradeItem.getAttributeHandler().getPotentialType() == ItemType.TERMINATOR
                            || !upgradeItem.hasComponent(EnchantableComponent.class)) return false;
                    EnchantableComponent enchantable = upgradeItem.getComponent(EnchantableComponent.class);
                    boolean weapon = enchantable.getEnchantItemGroups().stream().anyMatch(Set.of(
                            EnchantItemGroups.SWORD, EnchantItemGroups.LONG_SWORD,
                            EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.GAUNTLET)::contains);
                    SkyBlockEnchantment scavenger = upgradeItem.getAttributeHandler()
                            .getEnchantment(EnchantmentType.SCAVENGER);
                    return weapon && scavenger != null && scavenger.level() == 5;
                },
                (SkyBlockItem upgradeItem, SkyBlockItem sacrificeItem, SkyBlockPlayer player) -> 0
        ));
        registerEnchantmentUpgrade("A_BEGINNERS_GUIDE_TO_PESTHUNTING", EnchantmentType.PESTERMINATOR,
                5, 6, Set.of(EnchantItemGroups.ARMOR));
        registerEnchantmentUpgrade("VIBRANT_CORAL", EnchantmentType.SCUBA,
                5, 6, Set.of(EnchantItemGroups.ARMOR));
        registerEnchantmentUpgrade("SEVERED_PINCER", EnchantmentType.FRAIL,
                6, 7, Set.of(EnchantItemGroups.FISHING_ROD));
        registerEnchantmentUpgrade("ENSNARED_SNAIL", EnchantmentType.BANE_OF_ARTHROPODS,
                6, 7, weaponGroups());
        registerEnchantmentUpgrade("POINTY_EYE", EnchantmentType.CRITICAL,
                6, 7, weaponGroups());
        registerEnchantmentUpgrade("SEVERED_HAND", EnchantmentType.SMITE,
                6, 7, weaponGroups());
        registerEnchantmentUpgrade("GOLD_BOTTLE_CAP", EnchantmentType.LUCK_OF_THE_SEA,
                6, 7, Set.of(EnchantItemGroups.FISHING_ROD));
        registerEnchantmentUpgrade("CHAIN_OF_THE_END_TIMES", EnchantmentType.CHARM,
                5, 6, Set.of(EnchantItemGroups.FISHING_ROD));
        registerEnchantmentUpgrade("FATEFUL_STINGER", EnchantmentType.VENOMOUS,
                6, 7, weaponGroups());
        registerEnchantmentUpgrade("OCTOPUS_TENDRIL", EnchantmentType.SPIKED_HOOK,
                6, 7, Set.of(EnchantItemGroups.FISHING_ROD));
        registerEnchantmentUpgrade("END_STONE_IDOL", EnchantmentType.ENDER_SLAYER,
                6, 7, weaponGroups());
        registerEnchantmentUpgrade("TROUBLED_BUBBLE", EnchantmentType.PISCARY,
                6, 7, Set.of(EnchantItemGroups.FISHING_ROD));
        register("DITTO_BLOB", new AnvilCombineHandler(
                (upgradeItem, _) -> DittoDecorationComponent.copy(upgradeItem),
                (_, upgradeItem, _) -> DittoDecorationComponent.canCopy(upgradeItem),
                (_, _, _) -> 0
        ));
        register("PORTALIZER", new AnvilCombineHandler(
                (upgradeItem, _) -> upgradeItem.transformInto(portal(upgradeItem).getPortalItem()),
                (_, upgradeItem, _) -> upgradeItem.getAmount() == 1 && portal(upgradeItem) != null,
                (_, _, _) -> 0
        ));
        register("POCKET_SACK_IN_A_SACK", new AnvilCombineHandler(
                (upgradeItem, _) -> upgradeItem.getAttributeHandler()
                        .setPocketSacks(upgradeItem.getAttributeHandler().getPocketSacks() + 1),
                (_, upgradeItem, _) -> upgradeItem.getAmount() == 1 && upgradeItem.hasComponent(SackComponent.class)
                        && upgradeItem.getAttributeHandler().getPocketSacks() < SackComponent.MAX_POCKET_SACKS,
                (_, _, _) -> 0
        ));
        registerStackingBook("CHAMPION", EnchantmentType.CHAMPION);
        registerStackingBook("COMPACT", EnchantmentType.COMPACT);
        registerStackingBook("CULTIVATING", EnchantmentType.CULTIVATING);
        registerStackingBook("EXPERTISE", EnchantmentType.EXPERTISE);
        registerStackingBook("HECATOMB", EnchantmentType.HECATOMB);
        registerStackingBook("TOXOPHILITE", EnchantmentType.TOXOPHILITE);
        register("ENCHANTED_BOOK", new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> {
                    if (UltimateEnchantments.isUltimateBook(sacrificeItem)) {
                        upgradeItem.getAttributeHandler().addEnchantment(UltimateEnchantments.combine(upgradeItem, sacrificeItem));
                        return;
                    }
                    EnchantedBookCombiner.combine(upgradeItem, sacrificeItem)
                            .forEach(upgradeItem.getAttributeHandler()::applyEnchantment);
                },
                (player, upgradeItem, sacrificeItem) -> {
                    if (UltimateEnchantments.isUltimateBook(sacrificeItem)) {
                        return UltimateEnchantments.canCombine(player, upgradeItem, sacrificeItem);
                    }
                    List<SkyBlockEnchantment> combined = EnchantedBookCombiner.combine(upgradeItem, sacrificeItem);
                    return !combined.isEmpty() && (EnchantedBookCombiner.isBook(upgradeItem)
                            || combined.stream().allMatch(enchantment -> enchantment.isUsableBy(player)));
                },
                (SkyBlockItem upgradeItem, SkyBlockItem sacrificeItem, SkyBlockPlayer player) -> {
                    if (UltimateEnchantments.isUltimateBook(sacrificeItem)) {
                        SkyBlockEnchantment result = UltimateEnchantments.combine(upgradeItem, sacrificeItem);
                        return result.type().getApplyCost(result.level(), player);
                    }
                    return EnchantedBookCombiner.getCost(upgradeItem, sacrificeItem, player);
                }
        ));
    }

    /** A stacking enchantment is applied at level 1 and then grows with the item it is on. */
    private static void registerStackingBook(String id, EnchantmentType type) {
        register(id, new AnvilCombineHandler(
                (upgradeItem, _) -> upgradeItem.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(type, 1)),
                (_, upgradeItem, _) -> upgradeItem.hasComponent(EnchantableComponent.class)
                        && !upgradeItem.getAttributeHandler().hasEnchantment(type)
                        && type.getEnch().getGroups().stream()
                        .anyMatch(upgradeItem.getComponent(EnchantableComponent.class).getEnchantItemGroups()::contains),
                (_, _, player) -> type.getApplyCost(1, player)
        ));
    }

    private static void registerEnchantmentUpgrade(String id, EnchantmentType type,
                                                    int requiredLevel, int upgradedLevel,
                                                    Set<EnchantItemGroups> groups) {
        register(id, new AnvilCombineHandler(
                (upgradeItem, sacrificeItem) -> {
                    upgradeItem.getAttributeHandler().removeEnchantment(type);
                    upgradeItem.getAttributeHandler().addEnchantment(
                            new SkyBlockEnchantment(type, upgradedLevel));
                },
                (player, upgradeItem, sacrificeItem) -> {
                    if (!upgradeItem.hasComponent(EnchantableComponent.class)) return false;
                    EnchantableComponent enchantable = upgradeItem.getComponent(EnchantableComponent.class);
                    SkyBlockEnchantment enchantment = upgradeItem.getAttributeHandler().getEnchantment(type);
                    return groups.stream().anyMatch(enchantable.getEnchantItemGroups()::contains)
                            && enchantment != null && enchantment.level() == requiredLevel;
                },
                (SkyBlockItem upgradeItem, SkyBlockItem sacrificeItem, SkyBlockPlayer player) -> 0
        ));
    }

    private static Set<EnchantItemGroups> weaponGroups() {
        return Set.copyOf(EnchantItemGroups.MELEE_WEAPONS);
    }

    private static @Nullable PortalDestination portal(SkyBlockItem scroll) {
        return scroll.hasComponent(TravelScrollComponent.class)
                ? PortalDestination.of(scroll.getComponent(TravelScrollComponent.class).getTravelScrollType()) : null;
    }

    private static ItemModifier modifier(SkyBlockItem sacrificeItem) {
        return ItemModifier.of(sacrificeItem.getAttributeHandler().getPotentialType());
    }

    /** Pets, pet items, rod parts and reforge stones are the only items that cannot be recombobulated. */
    public static boolean canRecombobulate(SkyBlockItem item) {
        return item.getAmount() == 1 && !item.getAttributeHandler().isRecombobulated()
                && !item.hasComponent(PetComponent.class) && !item.hasComponent(PetItemComponent.class)
                && !item.hasComponent(FishingRodPartComponent.class) && !item.hasComponent(ReforgeStoneComponent.class);
    }

    /**
     * Pays for and applies one {@code sacrificeItem}, shared by the Anvil and The Hex. The caller takes the sacrificed
     * item away.
     *
     * @return the upgraded copy, or null if it cannot be applied or paid
     */
    public static @Nullable SkyBlockItem combine(SkyBlockPlayer player, SkyBlockItem upgradeItem, SkyBlockItem sacrificeItem) {
        if (!sacrificeItem.hasComponent(AnvilCombinableComponent.class)) return null;
        AnvilCombinableComponent component = sacrificeItem.getComponent(AnvilCombinableComponent.class);
        if (!component.canApply(player, upgradeItem, sacrificeItem)) return null;

        int requiredLevels = component.applyCostLevels(upgradeItem, sacrificeItem, player);
        if (player.getLevel() < requiredLevels) {
            player.sendMessage(Text.key("gui_anvil.not_enough_levels"));
            return null;
        }
        if (!component.onCraft(player, upgradeItem, sacrificeItem)) return null;
        player.getEnchantmentHandler().spendLevels(requiredLevels);

        SkyBlockItem result = new SkyBlockItem(upgradeItem.getItemStack());
        component.apply(result, sacrificeItem);
        return result;
    }

    public static void register(String id, AnvilCombineHandler handler) {
        REGISTERED_HANDLERS.put(id, handler);
    }

    public static AnvilCombineHandler getHandler(String id) {
        return REGISTERED_HANDLERS.get(id);
    }
}
