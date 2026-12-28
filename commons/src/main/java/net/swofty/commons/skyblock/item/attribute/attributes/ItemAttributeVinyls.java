package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** How many Pest Vinyls a Carrot-Colored Vinyl Set holds. */
public class ItemAttributeVinyls extends ItemAttribute<Integer> {
    @Override
    public String getKey() {
        return "vinyls";
    }

    @Override
    public Integer getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return 0;
    }

    @Override
    public Integer loadFromString(String string) {
        return Integer.parseInt(string);
    }

    @Override
    public String saveIntoString() {
        return this.value.toString();
    }
}
