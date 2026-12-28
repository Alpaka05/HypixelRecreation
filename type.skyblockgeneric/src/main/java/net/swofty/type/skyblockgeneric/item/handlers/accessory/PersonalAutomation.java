package net.swofty.type.skyblockgeneric.item.handlers.accessory;

import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.EnchantedComponent;
import net.swofty.type.skyblockgeneric.item.components.PotionDataComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The Personal Compactor, which crafts enchanted items out of loot, and the Personal Deletor, which discards it. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PersonalAutomation {
    private static final String FILTER_ATTRIBUTE = "accessory_filter";
    private static final Map<ItemType, Integer> COMPACTOR_SLOTS = Map.of(
            ItemType.PERSONAL_COMPACTOR_4000, 1, ItemType.PERSONAL_COMPACTOR_5000, 3,
            ItemType.PERSONAL_COMPACTOR_6000, 7, ItemType.PERSONAL_COMPACTOR_7000, 12);
    /** The compactors that work inside the sacks instead of the inventory, with the only collection they accept. */
    private static final Map<ItemType, CollectionCategories> SACK_COMPACTORS = Map.of(
            ItemType.PERSONAL_COMPACTOR_FARMING_4000, CollectionCategories.FARMING,
            ItemType.PERSONAL_COMPACTOR_MINING_4000, CollectionCategories.MINING,
            ItemType.PERSONAL_COMPACTOR_COMBAT_4000, CollectionCategories.COMBAT,
            ItemType.PERSONAL_COMPACTOR_FORAGING_4000, CollectionCategories.FORAGING,
            ItemType.PERSONAL_COMPACTOR_FISHING_4000, CollectionCategories.FISHING,
            ItemType.PERSONAL_COMPACTOR_HUSBANDRY_4000, CollectionCategories.FARMING);
    private static final Set<ItemType> ANIMAL_PRODUCTS = Set.of(ItemType.LEATHER, ItemType.PORKCHOP, ItemType.CHICKEN,
            ItemType.MUTTON, ItemType.RABBIT, ItemType.FEATHER);
    private static final int SACK_COMPACTOR_SLOTS = 1;
    private static final double UNCOMPACTED_SHARE = 0.25;
    private static final Map<ItemType, Integer> DELETOR_SLOTS = Map.of(
            ItemType.PERSONAL_DELETOR_4000, 7, ItemType.PERSONAL_DELETOR_5000, 14,
            ItemType.PERSONAL_DELETOR_6000, 21, ItemType.PERSONAL_DELETOR_7000, 28);
    private static final Map<ItemType, Optional<Compaction>> COMPACTIONS = new ConcurrentHashMap<>();

    /** Puts loot into the inventory unless a Deletor discards it, and compacts what is there afterwards. */
    public static void receive(SkyBlockPlayer player, SkyBlockItem loot) {
        if (isDeleted(player, loot.getAttributeHandler().getPotentialType())) return;
        player.addAndUpdateItem(loot);
        compact(player);
    }

    public static boolean isCompactor(ItemType accessory) {
        return COMPACTOR_SLOTS.containsKey(accessory) || SACK_COMPACTORS.containsKey(accessory);
    }

    public static int slots(ItemType accessory) {
        if (SACK_COMPACTORS.containsKey(accessory)) return SACK_COMPACTOR_SLOTS;
        return COMPACTOR_SLOTS.getOrDefault(accessory, DELETOR_SLOTS.getOrDefault(accessory, 0));
    }

    public static List<ItemType> filter(SkyBlockItem accessory) {
        String stored = (String) accessory.getAttribute(FILTER_ATTRIBUTE).getValue();
        return Arrays.stream(stored.split(","))
                .filter(name -> !name.isBlank())
                .map(ItemType::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public static void setFilter(SkyBlockItem accessory, List<ItemType> filter) {
        accessory.getAttribute(FILTER_ATTRIBUTE)
                .setValue(filter.stream().map(ItemType::name).collect(Collectors.joining(",")));
    }

    public static boolean canFilter(ItemType accessory, SkyBlockItem candidate) {
        ItemType type = candidate.getAttributeHandler().getPotentialType();
        if (type == null) return false;
        if (SACK_COMPACTORS.containsKey(accessory)) {
            return compaction(type).map(Compaction::ingredient).filter(ingredient ->
                    CollectionCategories.getCategory(ingredient) == SACK_COMPACTORS.get(accessory).getCategory()
                            && (accessory == ItemType.PERSONAL_COMPACTOR_HUSBANDRY_4000) == ANIMAL_PRODUCTS.contains(ingredient)
            ).isPresent();
        }
        return isCompactor(accessory) ? compaction(type).isPresent() : !candidate.hasComponent(PotionDataComponent.class);
    }

    private static boolean isDeleted(SkyBlockPlayer player, ItemType loot) {
        return loot != null && configured(player, DELETOR_SLOTS.keySet()).contains(loot);
    }

    private static void compact(SkyBlockPlayer player) {
        for (ItemType result : configured(player, COMPACTOR_SLOTS.keySet())) {
            Compaction compaction = compaction(result).orElse(null);
            if (compaction == null || !compaction.recipe().getCanCraft().apply(player).allowed()) continue;
            int crafts = player.getAmountInInventory(compaction.ingredient()) / compaction.amount();
            for (int craft = 0; craft < crafts; craft++) {
                if (player.takeItem(compaction.ingredient(), compaction.amount()) == null) break;
                player.addAndUpdateItem(new SkyBlockItem(result, compaction.recipe().getResult().getAmount()));
            }
        }
    }

    /** Compacts an item that just went into the sacks, but leaves a quarter of their capacity as it is. */
    public static void compactSacks(SkyBlockPlayer player, ItemType stored) {
        for (ItemType result : configured(player, SACK_COMPACTORS.keySet())) {
            Compaction compaction = compaction(result).orElse(null);
            if (compaction == null || compaction.ingredient() != stored
                    || !compaction.recipe().getCanCraft().apply(player).allowed()) continue;
            int kept = (int) (player.getSackCapacity(stored) * UNCOMPACTED_SHARE);
            int crafts = (player.getSackItems().getAmount(stored) - kept) / compaction.amount();
            int made = crafts * compaction.recipe().getResult().getAmount();
            if (crafts <= 0) continue;
            SkyBlockItem compacted = new SkyBlockItem(result, made);
            boolean intoSack = player.canInsertItemIntoSacks(result, made);
            if (!intoSack && !player.canFitItem(compacted.getItemStack())) continue;
            player.getSackItems().decrease(stored, crafts * compaction.amount());
            if (intoSack) player.getSackItems().increase(result, made);
            else player.addAndUpdateItem(compacted);
        }
    }

    private static Set<ItemType> configured(SkyBlockPlayer player, Set<ItemType> accessories) {
        Set<ItemType> configured = new HashSet<>();
        for (SkyBlockItem accessory : player.getStatistics().getActiveAccessoryItems()) {
            if (accessories.contains(accessory.getAttributeHandler().getPotentialType())
                    && AccessoryToggle.isEnabled(accessory)) {
                configured.addAll(filter(accessory));
            }
        }
        return configured;
    }

    private static Optional<Compaction> compaction(ItemType result) {
        return COMPACTIONS.computeIfAbsent(result, PersonalAutomation::findCompaction);
    }

    /** Finds the recipe that makes an enchanted item out of nothing but one other item. */
    private static Optional<Compaction> findCompaction(ItemType result) {
        if (!new SkyBlockItem(result).hasComponent(EnchantedComponent.class)) return Optional.empty();
        for (SkyBlockRecipe<?> recipe : SkyBlockRecipe.getFromType(result)) {
            Set<ItemType> ingredients = new HashSet<>();
            int amount = 0;
            for (SkyBlockItem ingredient : recipe.getRecipeDisplay()) {
                if (ingredient == null || ingredient.isAir()) continue;
                ingredients.add(ingredient.getAttributeHandler().getPotentialType());
                amount += ingredient.getAmount();
            }
            if (ingredients.size() == 1 && !ingredients.contains(null)) {
                return Optional.of(new Compaction(ingredients.iterator().next(), amount, recipe));
            }
        }
        return Optional.empty();
    }

    private record Compaction(ItemType ingredient, int amount, SkyBlockRecipe<?> recipe) {
    }
}
