package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/** What an item has achieved for each of its stacking enchantments, e.g. {@code CHAMPION:51200,HECATOMB:4}. */
public class ItemAttributeStackingProgress extends ItemAttribute<Map<String, Long>> {
    @Override
    public String getKey() {
        return "stacking_enchantment_progress";
    }

    @Override
    public Map<String, Long> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return new HashMap<>();
    }

    @Override
    public Map<String, Long> loadFromString(String string) {
        Map<String, Long> progress = new HashMap<>();
        if (string.isEmpty()) return progress;
        for (String entry : string.split(",")) {
            String[] parts = entry.split(":");
            progress.put(parts[0], Long.parseLong(parts[1]));
        }
        return progress;
    }

    @Override
    public String saveIntoString() {
        return value.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .map(entry -> entry.getKey() + ":" + entry.getValue())
                .collect(Collectors.joining(","));
    }
}
