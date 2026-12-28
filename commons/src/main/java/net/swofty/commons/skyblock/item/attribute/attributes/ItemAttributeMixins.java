package net.swofty.commons.skyblock.item.attribute.attributes;

import java.util.List;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** The mixins brewed into a God Potion, in the order they were added. */
public class ItemAttributeMixins extends ItemAttribute<List<String>> {
    @Override
    public String getKey() {
        return "mixins";
    }

    @Override
    public List<String> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return List.of();
    }

    @Override
    public List<String> loadFromString(String string) {
        return string == null || string.isEmpty() ? List.of() : List.of(string.split(","));
    }

    @Override
    public String saveIntoString() {
        return String.join(",", getValue());
    }
}
