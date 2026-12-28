package net.swofty.commons.skyblock.item.attribute.attributes;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** The years of the New Year Cakes inside a New Year Cake Bag. */
public class ItemAttributeCakeBag extends ItemAttribute<List<Integer>> {
    @Override
    public String getKey() {
        return "new_year_cake_bag";
    }

    @Override
    public List<Integer> getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return List.of();
    }

    @Override
    public List<Integer> loadFromString(String string) {
        return string == null || string.isEmpty() ? List.of()
                : Arrays.stream(string.split(",")).map(Integer::valueOf).toList();
    }

    @Override
    public String saveIntoString() {
        return getValue().stream().map(String::valueOf).collect(Collectors.joining(","));
    }
}
