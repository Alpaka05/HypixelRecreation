package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.StackingEnchant;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentChampion implements StackingEnchant, DamageEventEnchant {
    private static final double[] COMBAT_WISDOM = {3, 3.78, 4.56, 5.33, 6.11, 6.89, 7.67, 8.44, 9.22, 10};
    private static final double[] COINS = {1.4, 1.8, 2.2, 2.6, 3, 3.4, 3.8, 4.2, 4.6, 5};
    private static final long[] REQUIREMENTS = {0, 50_000, 100_000, 250_000, 500_000, 1_000_000, 1_500_000,
            2_000_000, 2_500_000, 3_000_000};

    @Override
    public String getDescription(int level) {
        return "Gain <a>" + Ench.format(COMBAT_WISDOM[level - 1]) + "% <7>extra Combat XP. The 2nd hit on a mob grants <6>+"
                + Ench.format(COINS[level - 1]) + " coins <7>& <3>+" + experienceOrbs(level) + " <7>exp orbs.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(25, 25, 25, 25, 25, 25, 25, 25, 25, 25);
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Community Shop", 1, 1),
                new EnchantmentSource("Bazaar", 1, 1));
    }

    @Override
    public long[] getLevelRequirements() {
        return REQUIREMENTS;
    }

    @Override
    public String getProgressDescription(String amount) {
        return "Gain " + amount + " Combat XP";
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (!(target instanceof SkyBlockMob mob) || mob.getHitsBy(player.getUuid()) != 2) return;
        player.addCoins(COINS[level - 1]);
        player.addExperience(experienceOrbs(level));
    }

    public static double combatWisdom(int level) {
        return COMBAT_WISDOM[level - 1];
    }

    private static int experienceOrbs(int level) {
        return 5 + level * 2;
    }
}
