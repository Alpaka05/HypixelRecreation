package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentTitanKiller implements Ench, EnchFromTable, EventBasedEnchant, ConflictingEnch {
    private static final double[] BONUSES = {2, 4, 6, 8, 12, 16, 20};
    private static final double[] CAPS = {6, 12, 18, 24, 40, 60, 80};

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt by <a>" + Ench.format(BONUSES[level - 1])
                + "% <7>for every <a>100 <stat:defense> <7>your target has up to <a>"
                + Ench.format(CAPS[level - 1]) + "%<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 100, 200);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 28;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 6, 7),
                new EnchantmentSource("Bazaar", 6, 7));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.GIANT_KILLER);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SkyBlockMob mob)) return ItemStatistics.empty();
        double defense = Math.max(0, mob.getBaseStatistics().getOverall(ItemStatistic.DEFENSE));
        double bonus = Math.min(defense / 100 * BONUSES[level - 1], CAPS[level - 1]);
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, bonus).build();
    }
}
