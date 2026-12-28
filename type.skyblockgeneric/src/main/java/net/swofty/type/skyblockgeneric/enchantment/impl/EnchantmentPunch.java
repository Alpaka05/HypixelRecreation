package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentPunch extends TableEnchantment implements DamageEventEnchant {
    private static final EnchantmentKnockback KNOCKBACK = new EnchantmentKnockback();

    public EnchantmentPunch() {
        super(2, CustomCollectionAward.PUNCH_DISCOUNT, new int[]{15, 30}, List.of(EnchantItemGroups.BOW));
    }

    @Override
    public String getDescription(int level) {
        return "Increases arrow knockback by <a>" + EnchantmentKnockback.KNOCKBACK_BLOCKS[level - 1] + " blocks<7>.";
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        KNOCKBACK.onDamageDealt(player, target, damageDealt, level);
    }
}
