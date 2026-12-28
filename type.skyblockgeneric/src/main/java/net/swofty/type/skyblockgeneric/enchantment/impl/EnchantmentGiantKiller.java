package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.attribute.Attribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentGiantKiller implements Ench, EnchFromTable, EventBasedEnchant, ConflictingEnch {
    private static final double[] BONUSES = {0.1, 0.2, 0.3, 0.4, 0.6, 0.9, 1.2};
    private static final double[] CAPS = {5, 10, 15, 20, 30, 45, 65};

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt by <a>" + Ench.format(BONUSES[level - 1])
                + "% <7>for each percent of extra health that your target has above you up to <a>"
                + Ench.format(CAPS[level - 1]) + "%<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(10, 20, 30, 40, 50, 100, 200)
                .discounted(player, CustomCollectionAward.GIANT_KILLER_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 8;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Dark Auction", 6, 6),
                new EnchantmentSource("Experiments", 6, 7),
                new EnchantmentSource("Bazaar", 6, 7),
                new EnchantmentSource("Catacombs", 7, 7));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.TITAN_KILLER);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        double playerHealth = causer.getStatistics().allStatistics().getOverall(ItemStatistic.HEALTH);
        double targetHealth = receiver.getAttributeValue(Attribute.MAX_HEALTH);
        if (targetHealth <= playerHealth) return ItemStatistics.empty();

        double extraHealthPercent = (targetHealth - playerHealth) / playerHealth * 100;
        double bonus = Math.min(extraHealthPercent * BONUSES[level - 1], CAPS[level - 1]);
        return ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DAMAGE, bonus).build();
    }
}
