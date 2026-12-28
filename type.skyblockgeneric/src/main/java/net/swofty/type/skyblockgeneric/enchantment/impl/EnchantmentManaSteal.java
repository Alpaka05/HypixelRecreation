package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentManaSteal implements Ench, DamageEventEnchant, ConflictingEnch {
    private static final double[] MANA_PERCENTAGES = {0.25, 0.5, 0.75};

    @Override
    public String getDescription(int level) {
        return "Regain <b>" + Ench.format(MANA_PERCENTAGES[level - 1]) + "% <7>of your mana on hit.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 20;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Voidgloom Seraph", 1, 1),
                new EnchantmentSource("Bazaar", 1, 3));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.LIFE_STEAL, EnchantmentType.DRAIN);
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (!(target instanceof SkyBlockMob)) return;
        float maximumMana = player.getMaxMana();
        player.setMana(Math.min(maximumMana, player.getMana() + (float) (maximumMana * MANA_PERCENTAGES[level - 1] / 100)));
    }
}
