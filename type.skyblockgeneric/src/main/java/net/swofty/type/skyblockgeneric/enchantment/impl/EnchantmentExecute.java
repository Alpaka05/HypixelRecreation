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

public class EnchantmentExecute implements Ench, EnchFromTable, EventBasedEnchant, ConflictingEnch {
    private static final double[] BONUSES = {0.2, 0.4, 0.6, 0.8, 1, 1.25};

    @Override
    public String getDescription(int level) {
        return "Increases damage dealt by <a>" + Ench.format(BONUSES[level - 1])
                + "% <7>for each percent of health missing on your target.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 40, 50, 200)
                .discounted(player, CustomCollectionAward.EXECUTE_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 14;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Dark Auction", 6, 6),
                new EnchantmentSource("Experiments", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.PROSECUTE);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        double missingPercent = 100 - receiver.getHealth() / receiver.getAttributeValue(Attribute.MAX_HEALTH) * 100;
        return ItemStatistics.builder()
                .withAdditivePercentage(ItemStatistic.DAMAGE, Math.max(0, missingPercent) * BONUSES[level - 1]).build();
    }
}
