package net.swofty.type.skyblockgeneric.accessory;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryRegistry {
    public static final String ABICASE_FAMILY = "ABICASE";
    private static final File ACCESSORIES_FILE = new File("./configuration/skyblock/accessories.yml");

    private static volatile Map<String, Tier> tiers = Map.of();
    private static volatile Map<String, Integer> powerMultipliers = Map.of();
    private static volatile Set<String> dungeonAccessories = Set.of();

    public record Tier(String family, int tier) {
    }

    public static void load() {
        load(ACCESSORIES_FILE);
    }

    @SuppressWarnings("unchecked")
    public static void load(File file) {
        Map<String, Object> root;
        try {
            root = YamlFileUtils.loadYaml(file);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read accessories file: " + file.getAbsolutePath(), exception);
        }

        Map<String, Tier> loaded = new HashMap<>();
        ((Map<String, List<Object>>) root.get("families")).forEach((family, familyTiers) -> {
            for (int tier = 0; tier < familyTiers.size(); tier++) {
                Object entry = familyTiers.get(tier);
                List<String> items = entry instanceof List<?> list ? (List<String>) list : List.of((String) entry);
                for (String item : items) {
                    if (loaded.put(item, new Tier(family, tier)) != null)
                        throw new IllegalStateException(item + " is listed in more than one accessory family");
                }
            }
        });
        tiers = Map.copyOf(loaded);
        powerMultipliers = Map.copyOf((Map<String, Integer>) root.get("power_multipliers"));
        dungeonAccessories = Set.copyOf((List<String>) root.get("dungeon_accessories"));
    }

    /** Accessories that are not part of an upgrade line form a family of their own. */
    public static Tier tierOf(ItemType type) {
        Tier tier = tiers.get(type.name());
        return tier == null ? new Tier(type.name(), 0) : tier;
    }

    public static int powerMultiplier(ItemType type) {
        return powerMultipliers.getOrDefault(type.name(), 1);
    }

    public static boolean isDungeonAccessory(ItemType type) {
        return dungeonAccessories.contains(type.name());
    }
}
