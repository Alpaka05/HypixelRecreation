package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

import java.util.List;

public final class EnchantmentFlame extends TableEnchantment implements DamageEventEnchant {
    private static final EnchantmentFireAspect FIRE_ASPECT = new EnchantmentFireAspect();

    public EnchantmentFlame() {
        super(2, CustomCollectionAward.FLAME_DISCOUNT, new int[]{25, 50}, List.of(EnchantItemGroups.BOW));
    }

    @Override
    public String getDescription(int level) {
        return "Arrows ignite your enemies for <a>" + EnchantmentFireAspect.DURATION_SECONDS[level - 1] + "s<7>.";
    }

    /** Flame burns exactly like Fire Aspect of the same level. */
    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        FIRE_ASPECT.onDamageDealt(player, target, damageDealt, level);
    }
}
