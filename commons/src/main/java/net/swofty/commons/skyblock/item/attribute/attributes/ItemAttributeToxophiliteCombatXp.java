package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

public class ItemAttributeToxophiliteCombatXp extends ItemAttribute<Double> {
    @Override
    public String getKey() {
        return "toxophilite_combat_xp";
    }

    @Override
    public Double getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return 0D;
    }

    @Override
    public Double loadFromString(String string) {
        try {
            return Double.parseDouble(string);
        } catch (NumberFormatException e) {
            return 0D;
        }
    }

    @Override
    public String saveIntoString() {
        return String.valueOf(getValue());
    }
}
