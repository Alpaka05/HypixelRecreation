package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentFatalTempo extends UltimateEnchantment implements PlayerStatisticEnchant, DamageEventEnchant {
    private static final String BUFF = "FATAL_TEMPO";
    private static final int PERCENT_PER_LEVEL = 10;
    private static final int MAX_PERCENT = 200;
    private static final long DURATION_MS = 3_000;

    public EnchantmentFatalTempo() {
        super(37, COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET,
                EnchantItemGroups.FISHING_ROD, EnchantItemGroups.AXE, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Attacking increases your <stat:ferocity> <7>by <c>" + PERCENT_PER_LEVEL * level
                + "% <7>per hit, capped at <c>200% <7>for 3 seconds after your last attack.";
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        double percent = player.getAbilityHandler().getBuff(BUFF) + PERCENT_PER_LEVEL * level;
        player.getAbilityHandler().setBuff(BUFF, Math.min(MAX_PERCENT, percent), DURATION_MS);
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return percent(ItemStatistic.FEROCITY, player.getAbilityHandler().getBuff(BUFF));
    }
}
