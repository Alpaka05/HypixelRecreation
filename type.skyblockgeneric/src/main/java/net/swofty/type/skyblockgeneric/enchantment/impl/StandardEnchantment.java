package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Costs, item groups and sources of an enchantment as plain data. The costs start at {@code firstLevel}. */
abstract class StandardEnchantment implements Ench, ConflictingEnch {
    private final Map<Integer, Integer> costs = new LinkedHashMap<>();
    private final List<EnchantItemGroups> groups;
    private final List<EnchantmentSource> sources;

    protected StandardEnchantment(int firstLevel, int[] costs, List<EnchantItemGroups> groups, EnchantmentSource... sources) {
        for (int index = 0; index < costs.length; index++) {
            this.costs.put(firstLevel + index, costs[index]);
        }
        this.groups = groups;
        this.sources = List.of(sources);
    }

    protected Map<Integer, Integer> costs(SkyBlockPlayer player) {
        return costs;
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return new ApplyLevels(costs(player));
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return groups;
    }

    @Override
    public List<EnchantmentSource> getSources(SkyBlockPlayer player) {
        List<EnchantmentSource> all = Ench.super.getSources(player);
        all.addAll(sources);
        return all;
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of();
    }

    protected static ItemStatistics base(ItemStatistic statistic, double amount) {
        return ItemStatistics.builder().withBase(statistic, amount).build();
    }

    protected static String format(double value) {
        return new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.US)).format(value);
    }
}
