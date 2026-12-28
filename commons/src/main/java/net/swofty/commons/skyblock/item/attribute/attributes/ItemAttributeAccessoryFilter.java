package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** The item types a Personal Compactor or Deletor is set to, separated by commas. */
public class ItemAttributeAccessoryFilter extends ItemAttribute<String> {
    @Override
    public String getKey() {
        return "accessory_filter";
    }

    @Override
    public String getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return "";
    }

    @Override
    public String loadFromString(String string) {
        return string == null ? "" : string;
    }

    @Override
    public String saveIntoString() {
        return getValue() == null ? "" : getValue();
    }
}
