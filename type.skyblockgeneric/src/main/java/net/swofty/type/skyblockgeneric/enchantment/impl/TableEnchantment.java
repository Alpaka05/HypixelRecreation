package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** A {@link StandardEnchantment} the Enchantment Table offers from level 1 up to {@code maxTableLevel}. */
abstract class TableEnchantment extends StandardEnchantment implements EnchFromTable {
    private final int maxTableLevel;
    private final @Nullable CustomCollectionAward discount;

    protected TableEnchantment(int maxTableLevel, @Nullable CustomCollectionAward discount, int[] costs,
                               List<EnchantItemGroups> groups, EnchantmentSource... sources) {
        super(1, costs, groups, sources);
        this.maxTableLevel = maxTableLevel;
        this.discount = discount;
    }

    @Override
    protected Map<Integer, Integer> costs(SkyBlockPlayer player) {
        Map<Integer, Integer> costs = new LinkedHashMap<>(super.costs(player));
        if (discount != null && player.hasCustomCollectionAward(discount)) {
            costs.replaceAll((_, cost) -> (int) (cost * 0.75));
        }
        return costs;
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        Map<Integer, Integer> costs = costs(player);
        costs.keySet().removeIf(level -> level > maxTableLevel);
        return new TableLevels(costs);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return maxTableLevel;
    }

    @Override
    public int getRequiredBookshelfPower() {
        return 0;
    }
}
