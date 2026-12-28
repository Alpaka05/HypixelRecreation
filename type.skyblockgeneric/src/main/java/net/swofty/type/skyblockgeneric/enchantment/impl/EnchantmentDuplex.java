package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.minestom.server.entity.LivingEntity;
import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.enchantment.abstr.DamageEventEnchant;
import net.swofty.type.skyblockgeneric.enchantment.abstr.UltimateEnchantment;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;

public final class EnchantmentDuplex extends UltimateEnchantment implements DamageEventEnchant {
    private static final Tag<FireWeakness> FIRE_WEAKNESS = Tag.Transient("duplex_fire_weakness");
    private static final double ARROW_DAMAGE_PER_LEVEL = 0.04;
    private static final double FIRE_DAMAGE_PER_LEVEL = 0.1;
    private static final long DURATION_MS = 60_000;

    private record FireWeakness(double multiplier, long until) {
    }

    public EnchantmentDuplex() {
        super(28, COSTS, EnchantItemGroups.BOW);
    }

    @Override
    public String getDescription(int level) {
        return "Shoot a second arrow dealing <c>" + format(secondArrowDamage(level) * 100)
                + "% <7>of the first arrow's damage. Targets hit take <c>" + format(1 + FIRE_DAMAGE_PER_LEVEL * level)
                + "x <7>fire damage for <a>60s<7>.";
    }

    @Override
    public void onDamageDealt(SkyBlockPlayer player, LivingEntity target, double damageDealt, int level) {
        target.setTag(FIRE_WEAKNESS, new FireWeakness(1 + FIRE_DAMAGE_PER_LEVEL * level,
                System.currentTimeMillis() + DURATION_MS));
    }

    public static double secondArrowDamage(int level) {
        return ARROW_DAMAGE_PER_LEVEL * level;
    }

    public static double fireDamageMultiplier(LivingEntity target) {
        FireWeakness weakness = target.getTag(FIRE_WEAKNESS);
        return weakness == null || System.currentTimeMillis() >= weakness.until() ? 1 : weakness.multiplier();
    }
}
