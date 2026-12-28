package net.swofty.type.skyblockgeneric.fishing.registry;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;
import org.tinylog.Logger;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TreasureRegistry {
    private static final File TREASURES_FILE = new File("./configuration/skyblock/fishing/treasures.yml");
    private static volatile Map<String, List<TreasureDefinition>> treasures = Map.of();

    public static void loadAll() {
        try {
            treasures = load(TREASURES_FILE);
        } catch (Exception exception) {
            Logger.error(exception, "Failed to load fishing treasures");
        }
    }

    public static List<TreasureDefinition> getTreasures(String tableId) {
        return treasures.getOrDefault(tableId, List.of());
    }

    @SuppressWarnings("unchecked")
    public static Map<String, List<TreasureDefinition>> load(File file) throws IOException {
        Map<String, List<TreasureDefinition>> result = new HashMap<>();
        var tables = (Map<String, Map<String, List<Map<String, Object>>>>) YamlFileUtils.loadYaml(file).get("treasures");
        tables.forEach((tableId, tiers) -> {
            List<TreasureDefinition> definitions = new ArrayList<>();
            tiers.forEach((tier, entries) -> {
                for (Map<String, Object> entry : entries) {
                    String itemId = (String) entry.get("itemId");
                    if (!TreasureDefinition.COINS.equals(itemId) && ItemType.get(itemId) == null) {
                        Logger.warn("Skipping unknown treasure {} of {}", itemId, tableId);
                        continue;
                    }
                    int amount = ((Number) entry.get("amount")).intValue();
                    definitions.add(new TreasureDefinition(TreasureTier.valueOf(tier), itemId,
                        ((Number) entry.get("weight")).doubleValue(), amount,
                        ((Number) entry.getOrDefault("maxAmount", amount)).intValue(),
                        ((Number) entry.get("skillXp")).doubleValue()));
                }
            });
            result.put(tableId, List.copyOf(definitions));
        });
        return Map.copyOf(result);
    }
}
