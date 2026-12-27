package net.swofty.type.skyblockgeneric.minion;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.EnchantedComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MinionCompactor {
    private static final Map<ItemType, Compaction> BLOCKS = byInput(List.of(
            new Compaction(ItemType.MELON_SLICE, 9, ItemType.MELON_BLOCK),
            new Compaction(ItemType.RED_MUSHROOM, 9, ItemType.RED_MUSHROOM_BLOCK),
            new Compaction(ItemType.BROWN_MUSHROOM, 9, ItemType.BROWN_MUSHROOM_BLOCK),
            new Compaction(ItemType.SLIME_BALL, 9, ItemType.SLIME_BLOCK),
            new Compaction(ItemType.COAL, 9, ItemType.COAL_BLOCK),
            new Compaction(ItemType.IRON_INGOT, 9, ItemType.IRON_BLOCK),
            new Compaction(ItemType.GOLD_INGOT, 9, ItemType.GOLD_BLOCK),
            new Compaction(ItemType.DIAMOND, 9, ItemType.DIAMOND_BLOCK),
            new Compaction(ItemType.LAPIS_LAZULI, 9, ItemType.LAPIS_LAZULI_BLOCK),
            new Compaction(ItemType.REDSTONE, 9, ItemType.REDSTONE_BLOCK),
            new Compaction(ItemType.EMERALD, 9, ItemType.EMERALD_BLOCK),
            new Compaction(ItemType.ICE, 9, ItemType.PACKED_ICE),
            new Compaction(ItemType.QUARTZ, 4, ItemType.QUARTZ_BLOCK),
            new Compaction(ItemType.GLOWSTONE_DUST, 4, ItemType.GLOWSTONE),
            new Compaction(ItemType.SNOWBALL, 4, ItemType.SNOW_BLOCK),
            new Compaction(ItemType.CLAY_BALL, 4, ItemType.CLAY)
    ));
    private static volatile Map<ItemType, Compaction> enchanted;

    public record Compaction(ItemType input, int amount, ItemType output) {
    }

    public static void compact(IslandMinionData.IslandMinion minion) {
        if (minion.getExtensionData().hasMinionUpgrade(ItemType.COMPACTOR)) {
            compact(minion, BLOCKS);
        }
        if (minion.getExtensionData().hasMinionUpgrade(ItemType.SUPER_COMPACTOR_3000)) {
            compact(minion, getEnchantedCompactions());
        }
    }

    /** Undoes every compaction, 2 enchanted cobblestone become 320 cobblestone. */
    public static ItemQuantifiable toCollected(ItemType type, int amount) {
        Compaction source = Stream.of(BLOCKS, getEnchantedCompactions())
                .flatMap(compactions -> compactions.values().stream())
                .filter(compaction -> compaction.output() == type)
                .findFirst().orElse(null);
        return source == null ? new ItemQuantifiable(type, amount) : toCollected(source.input(), amount * source.amount());
    }

    private static void compact(IslandMinionData.IslandMinion minion, Map<ItemType, Compaction> compactions) {
        minion.getItemsInMinion().stream().map(ItemQuantifiable::getType).distinct()
                .map(compactions::get).filter(Objects::nonNull)
                .forEach(minion::compact);
    }

    private static Map<ItemType, Compaction> getEnchantedCompactions() {
        Map<ItemType, Compaction> known = enchanted;
        if (known != null) return known;

        List<Compaction> found = new ArrayList<>();
        for (ItemType type : ItemType.values()) {
            SkyBlockItem item = new SkyBlockItem(type);
            if (!item.hasComponent(EnchantedComponent.class)) continue;
            item.getComponent(EnchantedComponent.class).getRecipes().stream()
                    .map(recipe -> toCompaction(recipe, type))
                    .filter(Objects::nonNull)
                    .forEach(found::add);
        }
        return enchanted = byInput(found);
    }

    private static @Nullable Compaction toCompaction(SkyBlockRecipe<?> recipe, ItemType output) {
        List<SkyBlockItem> ingredients = Arrays.stream(recipe.getRecipeDisplay())
                .filter(ingredient -> ingredient != null && ingredient.getAttributeHandler().getPotentialType() != ItemType.AIR)
                .toList();
        List<ItemType> types = ingredients.stream()
                .map(ingredient -> ingredient.getAttributeHandler().getPotentialType()).distinct().toList();
        if (types.size() != 1 || types.getFirst() == null || recipe.getAmount() != 1) return null;
        return new Compaction(types.getFirst(), ingredients.stream().mapToInt(SkyBlockItem::getAmount).sum(), output);
    }

    private static Map<ItemType, Compaction> byInput(List<Compaction> compactions) {
        Map<ItemType, Compaction> result = new EnumMap<>(ItemType.class);
        compactions.forEach(compaction -> result.putIfAbsent(compaction.input(), compaction));
        return Collections.unmodifiableMap(result);
    }
}
