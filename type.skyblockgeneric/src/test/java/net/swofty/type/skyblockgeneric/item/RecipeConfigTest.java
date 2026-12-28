package net.swofty.type.skyblockgeneric.item;

import net.swofty.commons.YamlFileUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("unchecked")
class RecipeConfigTest {
    private static final File CONFIGURATION = new File("../configuration/skyblock");
    private static final Map<String, Map<String, Object>> ITEMS = new HashMap<>();

    @BeforeAll
    static void readItems() throws IOException {
        for (File file : YamlFileUtils.getYamlFiles(new File(CONFIGURATION, "items"))) {
            var items = (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items");
            if (items == null) continue;
            for (Map<String, Object> item : items) {
                ITEMS.put(item.get("id").toString(), item);
            }
        }
    }

    @Test
    void everyIngredientExists() {
        Set<String> unknown = new HashSet<>();
        ITEMS.keySet().forEach(id -> recipes(id).forEach(recipe -> ingredients(recipe).stream()
                .filter(ingredient -> !ITEMS.containsKey(ingredient) && !ingredient.equals("AIR"))
                .forEach(ingredient -> unknown.add(id + " needs " + ingredient))));
        assertEquals(Set.of(), unknown);
    }

    @Test
    void everyCollectionUnlocksItemsThatCanBeCrafted() throws IOException {
        List<String> broken = new ArrayList<>();
        for (File file : YamlFileUtils.getYamlFiles(new File(CONFIGURATION, "collections"))) {
            for (Map<String, Object> collection : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("collections")) {
                for (Map<String, Object> tier : (List<Map<String, Object>>) collection.get("rewards")) {
                    for (Map<String, Object> reward : (List<Map<String, Object>>) tier.get("rewards")) {
                        if (!"RECIPE_UNLOCK".equals(reward.get("type"))) continue;
                        String item = ((Map<String, Object>) reward.get("data")).get("unlockedItemType").toString();
                        if (!isCraftable(item)) broken.add(collection.get("itemType") + " unlocks " + item);
                    }
                }
            }
        }
        assertEquals(List.of(), broken);
    }

    @Test
    void theBlazeLineCanBeCrafted() {
        for (String item : List.of("MOLTEN_POWDER", "INFERNO_VERTEX", "INFERNO_APEX", "INFERNO_MINION", "HYPERGOLIC_GABAGOOL",
                "INFERNO_FUEL_BLAZE_ROD", "INFERNO_HYPERGOLIC_CRUDE_GABAGOOL", "FIREDUST_DAGGER", "MAWDUST_DAGGER",
                "BURSTFIRE_DAGGER", "BURSTMAW_DAGGER", "HEARTFIRE_DAGGER", "HEARTMAW_DAGGER")) {
            assertTrue(isCraftable(item), item);
        }
    }

    private static boolean isCraftable(String item) {
        return ITEMS.containsKey(item)
                && (!recipes(item).isEmpty() || components(item).stream().anyMatch(component ->
                "MINION".equals(component.get("id")) || component.containsKey("item_id")));
    }

    private static List<Map<String, Object>> components(String item) {
        return (List<Map<String, Object>>) ITEMS.get(item).getOrDefault("components", List.of());
    }

    private static List<Map<String, Object>> recipes(String item) {
        return components(item).stream()
                .flatMap(component -> ((List<Map<String, Object>>) component.getOrDefault("recipes", List.of())).stream())
                .toList();
    }

    private static List<String> ingredients(Map<String, Object> recipe) {
        Object ingredients = recipe.get("ingredients");
        var values = ingredients instanceof Map<?, ?> map ? map.values() : (List<?>) ingredients;
        return values.stream().map(value -> ((Map<String, Object>) value).get("type").toString()).toList();
    }
}
