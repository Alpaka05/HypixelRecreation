package net.swofty.type.dwarvenmines.forge;

import lombok.experimental.UtilityClass;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class ForgeRecipes {
    private static final File FILE = new File("./configuration/skyblock/forge.yml");
    private static List<ForgeRecipe> recipes = List.of();

    public static void load() {
        load(FILE);
    }

    @SuppressWarnings("unchecked")
    static void load(File file) {
        try {
            recipes = ((List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("recipes")).stream()
                    .map(ForgeRecipes::parse)
                    .sorted(Comparator.comparingInt(ForgeRecipe::hotmTier))
                    .toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read " + file.getAbsolutePath(), exception);
        }
    }

    /** Every recipe, those with the lowest Heart of the Mountain requirement first. */
    public static List<ForgeRecipe> all() {
        return recipes;
    }

    @SuppressWarnings("unchecked")
    private static ForgeRecipe parse(Map<String, Object> entry) {
        Map<ItemType, Integer> ingredients = new LinkedHashMap<>();
        ((Map<String, Integer>) entry.get("ingredients"))
                .forEach((item, amount) -> ingredients.put(ItemType.valueOf(item), amount));
        return new ForgeRecipe(ItemType.valueOf((String) entry.get("item")), (int) entry.get("hotm"),
                collection((Map<String, Object>) entry.get("collection")),
                Duration.ofSeconds((int) entry.get("seconds")), (int) entry.getOrDefault("coins", 0),
                Collections.unmodifiableMap(ingredients));
    }

    private static @Nullable ForgeRecipe.CollectionTier collection(@Nullable Map<String, Object> entry) {
        return entry == null ? null
                : new ForgeRecipe.CollectionTier(ItemType.valueOf((String) entry.get("item")), (int) entry.get("tier"));
    }
}
