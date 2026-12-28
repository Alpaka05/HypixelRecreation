package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentRefrigerate extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final String BUFF = "REFRIGERATE";
    private static final long DURATION_MS = 10_000;
    private static final double MAX_DEFENSE = 150;

    public EnchantmentRefrigerate() {
        super(20, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Convert <a>" + format(manaPercent(level))
                + "% <7>of <b>Mana <7>used as <stat:defense> <7>for <a>10s<7>. <8>(Max 150 Defense)";
    }

    public static void onManaUsed(SkyBlockPlayer player, double mana) {
        if (mana <= 0 || UltimateEnchantments.wornLevels(player, EnchantmentType.REFRIGERATE).findAny().isEmpty()) return;
        player.getAbilityHandler().setBuff(BUFF, player.getAbilityHandler().getBuff(BUFF) + mana, DURATION_MS);
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        double mana = player.getAbilityHandler().getBuff(BUFF);
        return base(ItemStatistic.DEFENSE, Math.min(MAX_DEFENSE, mana * manaPercent(level) / 100));
    }

    private static double manaPercent(int level) {
        return 2.25 + 0.75 * level;
    }
}
