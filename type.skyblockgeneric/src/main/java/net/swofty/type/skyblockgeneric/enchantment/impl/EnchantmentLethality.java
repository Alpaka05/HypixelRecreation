package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.enchantment.debuff.LethalityDebuff;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentLethality implements Ench, EnchFromTable, DamageEventEnchant {
    @Override
    public String getDescription(int level) {
        return "Reduces the <stat:defense> <7>of your target by <a>"
                + Ench.format(LethalityDebuff.DEFENSE_REDUCTIONS[level - 1])
                + "% <7>for <6>4s <7>each time you hit them with melee. Stacks up to <a>4 <7>times.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 40, 50, 200)
                .discounted(player, CustomCollectionAward.LETHALITY_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(5);
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 14;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Catacombs", 6, 6),
                new EnchantmentSource("Bazaar", 6, 6));
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (target instanceof SkyBlockMob mob) LethalityDebuff.applyStack(mob, level);
    }
}
