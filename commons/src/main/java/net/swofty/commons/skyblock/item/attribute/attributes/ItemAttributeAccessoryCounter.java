package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** What an accessory has counted since it was obtained, e.g. the kills of the Blood God Crest. */
public class ItemAttributeAccessoryCounter extends ItemAttribute<Integer> {
    @Override
    public String getKey() {
        return "accessory_counter";
    }

    @Override
    public Integer getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return 0;
    }

    @Override
    public Integer loadFromString(String string) {
        return string == null || string.isEmpty() ? 0 : Integer.parseInt(string);
    }

    @Override
    public String saveIntoString() {
        return String.valueOf(getValue() == null ? 0 : getValue());
    }
}
