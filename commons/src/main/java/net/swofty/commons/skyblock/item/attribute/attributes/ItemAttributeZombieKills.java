package net.swofty.commons.skyblock.item.attribute.attributes;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** Kills counted by the Zombie Bulwark of a Revenant or Reaper Armor piece. */
public class ItemAttributeZombieKills extends ItemAttribute<Integer> {
    @Override
    public String getKey() {
        return "zombie_kills";
    }

    @Override
    public Integer getDefaultValue(@Nullable ItemStatistics defaultStatistics) {
        return 0;
    }

    @Override
    public Integer loadFromString(String string) {
        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    @Override
    public String saveIntoString() {
        return String.valueOf(getValue());
    }
}
