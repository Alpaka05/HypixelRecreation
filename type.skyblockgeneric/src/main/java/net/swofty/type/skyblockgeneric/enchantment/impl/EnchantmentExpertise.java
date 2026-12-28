package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentExpertise implements StackingEnchant {
    private static final double[] SEA_CREATURE_CHANCE = {0.6, 1.2, 1.8, 2.4, 3, 3.6, 4.2, 4.8, 5.4, 6};
    private static final long[] REQUIREMENTS = {0, 50, 100, 250, 500, 1_000, 2_500, 5_500, 10_000, 15_000};

    @Override
    public String getDescription(int level) {
        return "Grants <3>+" + Ench.format(SEA_CREATURE_CHANCE[level - 1]) + " <stat:sea_creature_chance> <7>and <3>+"
                + level * 2 + " <stat:fishing_wisdom> <7>when killing Sea Creatures.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(25, 25, 25, 25, 25, 25, 25, 25, 25, 25);
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return List.of(EnchantItemGroups.FISHING_ROD);
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Community Shop", 1, 1),
                new EnchantmentSource("Bazaar", 1, 1));
    }

    @Override
    public ItemStatistics getStatistics(int level) {
        return ItemStatistics.builder().withBase(ItemStatistic.SEA_CREATURE_CHANCE, SEA_CREATURE_CHANCE[level - 1]).build();
    }

    @Override
    public long[] getLevelRequirements() {
        return REQUIREMENTS;
    }

    @Override
    public String getProgressDescription(String amount) {
        return "Kill " + amount + " Sea Creatures";
    }

    public static double fishingWisdom(int level) {
        return level * 2;
    }
}
