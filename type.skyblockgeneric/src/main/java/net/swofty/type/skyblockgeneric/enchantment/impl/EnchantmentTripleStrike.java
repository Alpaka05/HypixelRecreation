package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.lion.FirstPounceAbility;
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

public class EnchantmentTripleStrike implements Ench, EnchFromTable, EventBasedEnchant, ConflictingEnch {
    private static final int BOOSTED_HITS = 3;

    @Override
    public String getDescription(int level) {
        return "Increases melee damage dealt by <a>" + level * 10 + "% <7>for the first <a>three <7>hits on a mob.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 30, 40, 75, 200);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(4);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 4;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 19;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 5, 5),
                new EnchantmentSource("Bazaar", 5, 5));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.FIRST_STRIKE);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SkyBlockMob mob) || mob.getHitsBy(causer.getUuid()) >= BOOSTED_HITS) {
            return ItemStatistics.empty();
        }
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE,
                level * 10D * FirstPounceAbility.multiplier(causer)).build();
    }
}
