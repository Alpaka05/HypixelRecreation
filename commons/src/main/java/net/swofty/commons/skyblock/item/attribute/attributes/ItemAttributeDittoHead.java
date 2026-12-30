package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** Texture and name of the head a Ditto Blob was used on, as {@code texture;name}, or empty. */
public class ItemAttributeDittoHead extends ItemAttribute<String> {
    @Override
    public String getKey() {
        return "ditto_head";
    }

    @Override
    public String getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return "";
    }

    @Override
    public String loadFromString(String string) {
        return string;
    }

    @Override
    public String saveIntoString() {
        return getValue();
    }
}
