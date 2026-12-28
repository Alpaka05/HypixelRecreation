package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.FishingHook;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentBobbinTime extends UltimateEnchantment implements PlayerStatisticEnchant, EventBasedEnchant {
    private static final List<ItemStatistic> FISHING_STATISTICS = List.of(
            ItemStatistic.FISHING_SPEED, ItemStatistic.SEA_CREATURE_CHANCE, ItemStatistic.DOUBLE_HOOK_CHANCE,
            ItemStatistic.TROPHY_FISH_CHANCE, ItemStatistic.TREASURE_CHANCE);
    private static final double PER_LEVEL = 0.2;
    private static final double RADIUS = 30;
    private static final int MAX_BOBBERS = 5;

    public EnchantmentBobbinTime() {
        super(24, 3, new int[]{100, 120, 140}, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        String amount = format(PER_LEVEL * level);
        return "Grants the following stats for each bobber within <a>30 blocks<7>, up to <b>5 <7>bobbers: <b>+" + amount
                + "% <7>to all <b>Fishing Stats<7>, <d>+" + amount + " <stat:tracking> <7>and <b>+" + amount
                + " <stat:magic_find> <7>on <3>Sea Creatures<7>.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        double amount = PER_LEVEL * level * FishingHook.countNear(player, RADIUS, MAX_BOBBERS);
        if (amount == 0) return ItemStatistics.empty();
        ItemStatistics.Builder statistics = ItemStatistics.builder().withBase(ItemStatistic.TRACKING, amount);
        FISHING_STATISTICS.forEach(statistic -> statistics.withAdditivePercentage(statistic, amount));
        return statistics.build();
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        if (!(receiver instanceof SeaCreatureMob)) return ItemStatistics.empty();
        return base(ItemStatistic.MAGIC_FIND, PER_LEVEL * level * FishingHook.countNear(causer, RADIUS, MAX_BOBBERS));
    }
}
