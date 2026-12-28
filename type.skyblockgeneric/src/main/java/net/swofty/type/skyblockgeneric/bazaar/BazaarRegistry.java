package net.swofty.type.skyblockgeneric.bazaar;

import lombok.experimental.UtilityClass;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@UtilityClass
public class BazaarRegistry {
    private static final File FILE = new File("./configuration/skyblock/bazaar.yml");
    private static final Map<BazaarCategories, List<BazaarItemSet>> SETS = new EnumMap<>(BazaarCategories.class);
    private static final Map<String, BazaarProduct> PRODUCTS = new LinkedHashMap<>();
    private static final Map<String, String> ESSENCE_TEXTURES = new HashMap<>();
    private static final Map<BazaarProduct, BazaarItemSet> SET_BY_PRODUCT = new LinkedHashMap<>();

    public static void loadAll() {
        loadAll(FILE);
    }

    @SuppressWarnings("unchecked")
    static void loadAll(File file) {
        SETS.clear();
        PRODUCTS.clear();
        SET_BY_PRODUCT.clear();
        try {
            Map<String, Object> root = YamlFileUtils.loadYaml(file);
            ESSENCE_TEXTURES.putAll((Map<String, String>) root.get("essenceTextures"));
            Map<String, String> aliases = (Map<String, String>) root.get("aliases");
            ((Map<String, List<Map<String, Object>>>) root.get("categories")).forEach((category, sets) ->
                    SETS.put(BazaarCategories.valueOf(category), readSets(sets, aliases)));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read " + file.getAbsolutePath(), exception);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<BazaarItemSet> readSets(List<Map<String, Object>> entries, Map<String, String> aliases) {
        List<BazaarItemSet> sets = new ArrayList<>();
        for (Map<String, Object> entry : entries) {
            List<BazaarProduct> products = new ArrayList<>();
            for (String id : (List<String>) entry.getOrDefault("products", List.of())) {
                BazaarProduct product = BazaarProduct.byId(aliases.getOrDefault(id, id));
                if (product != null && PRODUCTS.putIfAbsent(product.id(), product) == null) products.add(product);
            }
            List<BazaarItemSet> groups = readSets((List<Map<String, Object>>) entry.getOrDefault("groups", List.of()), aliases);
            if (products.isEmpty() && groups.isEmpty()) continue;

            BazaarItemSet set = new BazaarItemSet((String) entry.get("name"), List.copyOf(products), groups);
            products.forEach(product -> SET_BY_PRODUCT.put(product, set));
            sets.add(set);
        }
        return List.copyOf(sets);
    }

    static String getEssenceTexture(Essence essence) {
        return ESSENCE_TEXTURES.get(essence.name());
    }

    public static List<BazaarItemSet> getSets(BazaarCategories category) {
        return SETS.getOrDefault(category, List.of());
    }

    public static @Nullable BazaarProduct getProduct(String id) {
        return PRODUCTS.get(id);
    }

    public static @Nullable BazaarProduct getProduct(SkyBlockItem item) {
        ItemType type = item.getAttributeHandler().getPotentialType();
        if (type == null) return null;
        if (type != ItemType.ENCHANTED_BOOK) return PRODUCTS.get(type.name());
        return PRODUCTS.values().stream().filter(product -> product.matches(item)).findFirst().orElse(null);
    }

    public static List<BazaarProduct> search(String query) {
        String normalized = query.toLowerCase().trim();
        return PRODUCTS.values().stream()
                .filter(product -> product.displayName().toLowerCase().contains(normalized))
                .toList();
    }

    public static BazaarItemSet getSet(BazaarProduct product) {
        return SET_BY_PRODUCT.get(product);
    }

    public static BazaarCategories getCategory(BazaarProduct product) {
        return SETS.entrySet().stream()
                .filter(entry -> entry.getValue().stream().flatMap(BazaarItemSet::allProducts).anyMatch(product::equals))
                .map(Map.Entry::getKey)
                .findFirst().orElse(BazaarCategories.ODDITIES);
    }
}
