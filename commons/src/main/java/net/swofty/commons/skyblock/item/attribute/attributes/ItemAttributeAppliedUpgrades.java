package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;
import java.util.stream.Collectors;

/** How often each upgrade item (books, scrolls, enrichments ...) was applied, stored as {@code WET_BOOK:3,THE_ART_OF_WAR:1}. */
public class ItemAttributeAppliedUpgrades extends ItemAttribute<Map<ItemType, Integer>> {
    @Override
    public String getKey() {
        return "applied_upgrades";
    }

    @Override
    public Map<ItemType, Integer> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return Map.of();
    }

    @Override
    public Map<ItemType, Integer> loadFromString(String string) {
        Map<ItemType, Integer> applied = new EnumMap<>(ItemType.class);
        for (String entry : string.split(",")) {
            String[] parts = entry.split(":");
            ItemType type = parts.length == 2 ? ItemType.get(parts[0]) : null;
            if (type != null) applied.put(type, Integer.parseInt(parts[1]));
        }
        return applied;
    }

    @Override
    public String saveIntoString() {
        return getValue().entrySet().stream()
                .map(entry -> entry.getKey().name() + ":" + entry.getValue())
                .sorted()
                .collect(Collectors.joining(","));
    }
}
