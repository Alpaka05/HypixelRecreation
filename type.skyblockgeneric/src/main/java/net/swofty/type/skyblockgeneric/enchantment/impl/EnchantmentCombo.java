package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.lion.FirstPounceAbility;
import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EventBasedEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.KillEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentCombo extends UltimateEnchantment implements EventBasedEnchant, KillEventEnchant {
    private static final String BUFF = "COMBO";

    public EnchantmentCombo() {
        super(24, COSTS, EnchantItemGroups.SWORD, EnchantItemGroups.FISHING_WEAPON,
                EnchantItemGroups.LONG_SWORD, EnchantItemGroups.GAUNTLET);
    }

    @Override
    public String getDescription(int level) {
        return "Increases your damage by <c>+" + level + "% <7>per kill up to <a>" + 2 * level
                + " <7>kills within <a>" + 2 * level + "s<7>.";
    }

    @Override
    public void onMobKilled(SkyBlockPlayer player, SkyBlockMob killedMob, int level) {
        player.getAbilityHandler().setBuff(BUFF, kills(player, level) + 1, 2_000L * level);
    }

    @Override
    public ItemStatistics getStatisticsOnDamage(SkyBlockPlayer causer, LivingEntity receiver, int level) {
        return percent(ItemStatistic.DAMAGE, level * kills(causer, level) * FirstPounceAbility.multiplier(causer));
    }

    private static double kills(SkyBlockPlayer player, int level) {
        return Math.min(2 * level, player.getAbilityHandler().getBuff(BUFF));
    }
}
