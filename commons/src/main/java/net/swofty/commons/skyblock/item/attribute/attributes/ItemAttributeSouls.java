package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.stream.IntStream;

/** The souls a necromancer weapon has absorbed. */
public class ItemAttributeSouls extends ItemAttribute<List<ItemAttributeSouls.Soul>> {
    /** Everything needed to raise the monster again, on whichever island that happens. */
    public record Soul(String name, int level, String entityType, double health, double damage) {
    }

    @Override
    public String getKey() {
        return "necromancy_souls";
    }

    @Override
    public List<Soul> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return List.of();
    }

    @Override
    public List<Soul> loadFromString(String string) {
        if (string == null || string.isEmpty()) return List.of();
        JSONArray souls = new JSONArray(string);
        return IntStream.range(0, souls.length()).mapToObj(souls::getJSONObject)
                .map(soul -> new Soul(soul.getString("name"), soul.getInt("level"), soul.getString("type"),
                        soul.getDouble("health"), soul.getDouble("damage")))
                .toList();
    }

    @Override
    public String saveIntoString() {
        if (getValue().isEmpty()) return "";
        JSONArray souls = new JSONArray();
        getValue().forEach(soul -> souls.put(new JSONObject().put("name", soul.name()).put("level", soul.level())
                .put("type", soul.entityType()).put("health", soul.health()).put("damage", soul.damage())));
        return souls.toString();
    }
}
