package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.calendar.SkyBlockCalendar;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentSunset extends UltimateEnchantment implements PlayerStatisticEnchant {
    public EnchantmentSunset() {
        super(27, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "During the day, <e>+" + level + " <stat:overbloom><7>. During the night, <b>-" + level + "% Visitor Cooldown<7>.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return isDay() ? base(ItemStatistic.OVERBLOOM, level) : ItemStatistics.empty();
    }

    /** The share of the visitor cooldown that falls away while the player breaks crops. */
    public static double visitorCooldownReduction(SkyBlockPlayer player) {
        return isDay() ? 0 : UltimateEnchantments.wornLevels(player, EnchantmentType.SUNSET).sum() / 100D;
    }

    private static boolean isDay() {
        int hour = SkyBlockCalendar.getHour();
        return hour >= 6 && hour < 20;
    }
}
