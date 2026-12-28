package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.Player;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentLegion extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final List<ItemStatistic> COMBAT_STATISTICS = List.of(
            ItemStatistic.HEALTH, ItemStatistic.DEFENSE, ItemStatistic.STRENGTH, ItemStatistic.INTELLIGENCE,
            ItemStatistic.CRITICAL_CHANCE, ItemStatistic.CRITICAL_DAMAGE, ItemStatistic.BONUS_ATTACK_SPEED,
            ItemStatistic.ABILITY_DAMAGE, ItemStatistic.TRUE_DEFENSE, ItemStatistic.FEROCITY,
            ItemStatistic.HEALTH_REGENERATION, ItemStatistic.VITALITY, ItemStatistic.MENDING, ItemStatistic.SWING_RANGE);
    private static final double PERCENT_PER_LEVEL = 0.1;
    private static final double RADIUS = 30;
    private static final int MAX_PLAYERS = 20;

    public EnchantmentLegion() {
        super(34, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Increases all <c>Combat <7>stats by <e>" + format(PERCENT_PER_LEVEL * level)
                + "% <7>per player within <b>30 <7>blocks of you, up to <c>20 <7>players.";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        double percent = PERCENT_PER_LEVEL * level * nearbyPlayers(player);
        if (percent == 0) return ItemStatistics.empty();
        ItemStatistics.Builder statistics = ItemStatistics.builder();
        COMBAT_STATISTICS.forEach(statistic -> statistics.withAdditivePercentage(statistic, percent));
        return statistics.build();
    }

    private static int nearbyPlayers(SkyBlockPlayer player) {
        if (player.getInstance() == null) return 0;
        int nearby = 0;
        for (Player other : player.getInstance().getPlayers()) {
            if (other != player && other.getPosition().distanceSquared(player.getPosition()) <= RADIUS * RADIUS) nearby++;
        }
        return Math.min(MAX_PLAYERS, nearby);
    }
}
