package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentFlowstate extends UltimateEnchantment implements PlayerStatisticEnchant {
    private static final String BUFF = "FLOWSTATE";
    private static final int MAX_BLOCKS = 200;
    private static final long DURATION_MS = 10_000;

    public EnchantmentFlowstate() {
        super(15, new int[]{50, 100, 150}, EnchantItemGroups.PICKAXE, EnchantItemGroups.DRILL, EnchantItemGroups.GAUNTLET);
    }

    @Override
    public String getDescription(int level) {
        return "Consecutive blocks broken grant <6>+" + level
                + " <stat:mining_speed><7>. Stops after <a>10s <7>of not mining and caps at <a>200 <7>blocks.";
    }

    public static void onBlockMined(SkyBlockPlayer player, SkyBlockItem tool) {
        if (UltimateEnchantments.levelOn(tool, EnchantmentType.FLOWSTATE) == 0) return;
        double blocks = Math.min(MAX_BLOCKS, player.getAbilityHandler().getBuff(BUFF) + 1);
        player.getAbilityHandler().setBuff(BUFF, blocks, DURATION_MS);
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        return base(ItemStatistic.MINING_SPEED, level * player.getAbilityHandler().getBuff(BUFF));
    }
}
