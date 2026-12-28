package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.UltimateEnchantments;
import net.swofty.type.skyblockgeneric.enchantment.abstr.KillEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentBank extends UltimateEnchantment implements KillEventEnchant {
    private static final int SAVED_PERCENT_PER_LEVEL = 10;
    private static final double COINS_PER_LEVEL = 0.5;

    public EnchantmentBank() {
        super(16, COSTS, EnchantItemGroups.ARMOR);
    }

    @Override
    public String getDescription(int level) {
        return "Saves <6>" + SAVED_PERCENT_PER_LEVEL * level + "% <7>of your coins on death. Additionally, enemies drop <6>+"
                + COINS_PER_LEVEL * level + " coins <7>when killed.";
    }

    @Override
    public void onMobKilled(SkyBlockPlayer player, SkyBlockMob killedMob, int level) {
        player.addCoins(COINS_PER_LEVEL * level);
    }

    /** Which share of the coins a death would cost is still lost. */
    public static double lostShare(SkyBlockPlayer player) {
        int savedPercent = UltimateEnchantments.wornLevels(player, EnchantmentType.BANK).sum() * SAVED_PERCENT_PER_LEVEL;
        return 1 - Math.min(100, savedPercent) / 100D;
    }
}
