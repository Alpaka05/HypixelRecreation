package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentVicious implements Ench {
    @Override
    public String getDescription(int level) {
        return "Grants <a>+" + level + " <stat:ferocity><7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.startingAt(3, 60, 80, 100);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 5;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 26;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON, EnchantItemGroups.LONG_SWORD,
                EnchantItemGroups.GAUNTLET, EnchantItemGroups.BOW);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Barbarian Duke X", 3, 3),
                new EnchantmentSource("Dark Auction", 5, 5),
                new EnchantmentSource("Bazaar", 3, 5));
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withBase(ItemStatistic.FEROCITY, (double) level).build();
    }
}
