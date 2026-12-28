package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.ankylosaurus.UnyieldingAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentLastStand extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final String BUFF = "LAST_STAND";
    private static final String COOLDOWN = "LAST_STAND_COOLDOWN";
    private static final double HEALTH_THRESHOLD = 0.4;
    private static final double DEFENSE_PERCENT_PER_LEVEL = 2.5;
    private static final int VITALITY_PER_LEVEL = 2;
    private static final long DURATION_MS = 10_000;
    private static final long COOLDOWN_MS = 30_000;

    public EnchantmentLastStand() {
        super(30, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "When falling below <c>40% <stat:health><7>: Gain <a>+" + format(DEFENSE_PERCENT_PER_LEVEL * level)
                + "% <stat:defense> <7>for <a>10s <7>and regen <4>" + VITALITY_PER_LEVEL * level
                + " <stat:vitality><7>. <8>Cooldown: 30s";
    }

    public static void onHealthLost(SkyBlockPlayer player, float before, float after, float maxHealth) {
        double threshold = maxHealth * HEALTH_THRESHOLD;
        if (before < threshold || after >= threshold || player.getAbilityHandler().getBuff(COOLDOWN) > 0) return;
        int levels = UltimateEnchantments.wornLevels(player, EnchantmentType.LAST_STAND).sum();
        if (levels == 0) return;
        player.getAbilityHandler().setBuff(BUFF, 1, DURATION_MS);
        player.getAbilityHandler().setBuff(COOLDOWN, 1, COOLDOWN_MS);
        player.refundVitality((float) (levels * VITALITY_PER_LEVEL * UnyieldingAbility.multiplier(player)));
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        if (player.getAbilityHandler().getBuff(BUFF) == 0) return ItemStatistics.empty();
        return percent(ItemStatistic.DEFENSE, DEFENSE_PERCENT_PER_LEVEL * level * UnyieldingAbility.multiplier(player));
    }
}
