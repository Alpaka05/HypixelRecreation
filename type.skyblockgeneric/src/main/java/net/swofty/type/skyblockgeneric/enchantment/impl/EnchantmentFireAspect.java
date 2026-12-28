package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.type.skyblockgeneric.hunting.AttributeCombat;
import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.debuff.FireAspectDebuff;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentFireAspect implements Ench, EnchFromTable, DamageEventEnchant {
    static final int[] DURATION_SECONDS = {3, 4, 4};
    private static final double[] DAMAGE_PERCENTAGES = {3, 6, 9};

    @Override
    public String getDescription(int level) {
        return "Ignites your enemies for <a>" + DURATION_SECONDS[level - 1] + "s<7>, dealing <a>"
                + Ench.format(DAMAGE_PERCENTAGES[level - 1]) + "% <7>of your damage per second.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(15, 30, 45)
                .discounted(player, CustomCollectionAward.FIRE_ASPECT_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(2);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 2;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Millennia-Aged Blaze", 3, 3),
                new EnchantmentSource("Bazaar", 3, 3));
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (!(target instanceof SkyBlockMob mob)) return;
        FireAspectDebuff.ignite(player, mob, damageDealt * DAMAGE_PERCENTAGES[level - 1] / 100,
                (int) Math.round(DURATION_SECONDS[level - 1] * AttributeCombat.fireDurationMultiplier(player)
                        * ActiveEffectService.fireDurationMultiplier(player)));
    }
}
