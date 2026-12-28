package net.swofty.commons.skyblock.item.reforge;

import lombok.Getter;
import net.swofty.commons.skyblock.statistics.ItemStatistics;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;

@Getter
public class Reforge {
    private final String id;
    private final String name;
    private final String prefix;
    private final Set<ReforgeType> applicableTypes;
    private final BiFunction<ItemStatistics, Integer, ItemStatistics> calculation;
    /** Whether the blacksmith can roll it; all others come from a reforge stone or are no longer handed out. */
    private final boolean blacksmith;
    private final @Nullable String applicableSlot;
    private final Set<String> applicableItems;
    private final List<String> bonus;

    public Reforge(String id, String name, String prefix, Set<ReforgeType> applicableTypes,
                   BiFunction<ItemStatistics, Integer, ItemStatistics> calculation) {
        this(id, name, prefix, applicableTypes, calculation, true, null, Set.of(), List.of());
    }

    public Reforge(String id, String name, String prefix, Set<ReforgeType> applicableTypes,
                   BiFunction<ItemStatistics, Integer, ItemStatistics> calculation, boolean blacksmith,
                   @Nullable String applicableSlot, Set<String> applicableItems, List<String> bonus) {
        this.id = id;
        this.name = name;
        this.prefix = prefix;
        this.applicableTypes = applicableTypes;
        this.calculation = calculation;
        this.blacksmith = blacksmith;
        this.applicableSlot = applicableSlot;
        this.applicableItems = applicableItems;
        this.bonus = bonus;
    }

    public ItemStatistics getAfterCalculation(ItemStatistics statistics, Integer level) {
        return calculation.apply(statistics, level);
    }

    public boolean isApplicableTo(ReforgeType type) {
        return applicableTypes.contains(type);
    }

    @Override
    public String toString() {
        return "Reforge{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", prefix='" + prefix + '\'' +
                ", applicableTypes=" + applicableTypes +
                '}';
    }
}
