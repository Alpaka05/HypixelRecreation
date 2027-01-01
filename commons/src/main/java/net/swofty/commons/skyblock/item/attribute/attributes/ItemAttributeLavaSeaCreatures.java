package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/** The kinds of Lava Sea Creatures that were killed with a Chomp rod in the inventory. */
public class ItemAttributeLavaSeaCreatures extends ItemAttribute<Set<String>> {
    @Override
    public String getKey() {
        return "lava_sea_creatures";
    }

    @Override
    public Set<String> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return Set.of();
    }

    @Override
    public Set<String> loadFromString(String string) {
        return string == null || string.isEmpty() ? Set.of() : Set.of(string.split(","));
    }

    @Override
    public String saveIntoString() {
        return String.join(",", getValue());
    }
}
