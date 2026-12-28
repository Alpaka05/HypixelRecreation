package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.debuff.VenomousDebuff;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentVenomous implements Ench, EnchFromTable, DamageEventEnchant {
    @Override
    public String getDescription(int level) {
        return "Reduces the target's walk speed by <a>" + Ench.format(VenomousDebuff.SPEED_REDUCTIONS[level - 1])
                + "% <7>and deals <2>+" + Ench.format(VenomousDebuff.DAMAGE_PERCENTAGES[level - 1])
                + "% <7>of your damage per second per hit, stacking globally up to <2>40 <7>hits. Lasts <6>5s<7>.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 40, 50, 200, 0)
                .discounted(player, CustomCollectionAward.VENOMOUS_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 17;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Experiments", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6),
                new EnchantmentSource("Fateful Stinger", 7, 7));
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (target instanceof SkyBlockMob mob) VenomousDebuff.applyVenomous(player, mob, damageDealt, level);
    }
}
