package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** The channel a Blazetekk Ham Radio is tuned to, as its position in the list of channels. */
public class ItemAttributeRadioChannel extends ItemAttribute<Integer> {
    @Override
    public String getKey() {
        return "radio_channel";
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
        return String.valueOf(getValue());
    }
}
