package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** Whether a toggleable accessory was switched ON or OFF, or empty while it is in the state it came in. */
public class ItemAttributeAccessoryToggle extends ItemAttribute<String> {
    @Override
    public String getKey() {
        return "accessory_toggle";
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
