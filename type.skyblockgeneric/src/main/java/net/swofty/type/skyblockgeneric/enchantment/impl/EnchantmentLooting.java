package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentLooting implements Ench, EnchFromTable {
    private static final double[] MAGIC_FIND = {2.5, 5, 7.5, 10, 15, 20, 25};

    @Override
    public String getDescription(int level) {
        return "Grants <b>+" + Ench.format(MAGIC_FIND[level - 1]) + " <stat:magic_find><7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 75, 200)
                .discounted(player, CustomCollectionAward.LOOTING_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 3;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.FISHING_ROD, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.PICKAXE, EnchantItemGroups.DRILL, EnchantItemGroups.AXE,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Einary's Shop", 6, 6),
                new EnchantmentSource("Bazaar", 6, 7),
                new EnchantmentSource("Sphinx", 7, 7));
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withBase(ItemStatistic.MAGIC_FIND, MAGIC_FIND[level - 1]).build();
    }
}
