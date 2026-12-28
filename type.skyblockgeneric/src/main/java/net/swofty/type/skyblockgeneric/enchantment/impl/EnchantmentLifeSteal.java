package net.swofty.type.skyblockgeneric.enchantment.impl;

import lombok.NonNull;
import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.Ench;
import net.swofty.type.skyblockgeneric.enchantment.abstr.EnchFromTable;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public class EnchantmentLifeSteal implements Ench, EnchFromTable, DamageEventEnchant, ConflictingEnch {
    /** Levels VI and VII are out of reach for a book, the Blood-Soaked reforge raises the level instead. */
    private static final double[] HEALTH = {2.4, 4.8, 7.2, 9.6, 12, 14.4, 16.8};

    @Override
    public String getDescription(int level) {
        return "Heal <c>" + Ench.format(HEALTH[level - 1]) + "❤ <7>every time you hit a mob.";
    }

    @Override
    public ApplyLevels getLevelsToApply(@NonNull SkyBlockPlayer player) {
        return ApplyLevels.of(20, 25, 30, 50, 200)
                .discounted(player, CustomCollectionAward.LIFE_STEAL_DISCOUNT);
    }

    @Override
    public TableLevels getLevelsFromTableToApply(@NonNull SkyBlockPlayer player) {
        return getLevelsToApply(player).upTo(3);
    }

    @Override
    public int getMaximumCombinedLevel() {
        return 3;
    }

    @Override
    public int getRequiredEnchantingLevel() {
        return 5;
    }

    @Override
    public List<EnchantItemGroups> getGroups() {
        return EnchantItemGroups.MELEE_WEAPONS;
    }

    @Override
    public List<EnchantmentSource> getSourcesBesidesTable() {
        return List.of(new EnchantmentSource("Spooky Festival", 4, 4),
                new EnchantmentSource("Experiments", 4, 5),
                new EnchantmentSource("Bazaar", 4, 5));
    }

    @Override
    public List<EnchantmentType> getConflictingEnchantments() {
        return List.of(EnchantmentType.MANA_STEAL);
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        if (target instanceof SkyBlockMob) player.heal((float) HEALTH[level - 1]);
    }
}
