package net.swofty.type.skyblockgeneric.enchantment.abstr;

import lombok.Getter;
import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AxeComponent;
import net.swofty.type.skyblockgeneric.item.components.EnchantableComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** An enchantment of which an item can only hold one. It comes from books alone, never from the Enchantment Table. */
public abstract class UltimateEnchantment implements Ench {
    protected static final int[] COSTS = {50, 100, 150, 200, 250};
    protected static final int[] LOWER_COSTS = {45, 91, 136, 179, 223};

    @Getter
    private final int requiredEnchantingLevel;
    @Getter
    private final List<EnchantItemGroups> groups;
    private final TreeMap<Integer, Integer> costs = new TreeMap<>();

    protected UltimateEnchantment(int requiredEnchantingLevel, int[] costs, EnchantItemGroups... groups) {
        this(requiredEnchantingLevel, 1, costs, groups);
    }

    protected UltimateEnchantment(int requiredEnchantingLevel, int firstLevel, int[] costs, EnchantItemGroups... groups) {
        this.requiredEnchantingLevel = requiredEnchantingLevel;
        this.groups = List.of(groups);
        for (int index = 0; index < costs.length; index++) {
            this.costs.put(firstLevel + index, costs[index]);
        }
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return new ApplyLevels(Map.copyOf(costs));
    }

    public int getHighestLevel() {
        return costs.lastKey();
    }

    public int getMaximumCombinedLevel(@NonNull SkyBlockPlayer player) {
        return getHighestLevel();
    }

    public boolean canApplyTo(SkyBlockItem item) {
        if (groups.contains(EnchantItemGroups.AXE) && item.hasComponent(AxeComponent.class)) return true;
        return item.hasComponent(EnchantableComponent.class)
                && item.getComponent(EnchantableComponent.class).getEnchantItemGroups().stream().anyMatch(groups::contains);
    }

    protected static ItemStatistics base(ItemStatistic statistic, double amount) {
        return ItemStatistics.empty().addBase(statistic, amount);
    }

    protected static ItemStatistics percent(ItemStatistic statistic, double percent) {
        return ItemStatistics.empty().addAdditive(statistic, percent / 100);
    }

    protected static String format(double value) {
        return BigDecimal.valueOf(Math.round(value * 100), 2).stripTrailingZeros().toPlainString();
    }
}
