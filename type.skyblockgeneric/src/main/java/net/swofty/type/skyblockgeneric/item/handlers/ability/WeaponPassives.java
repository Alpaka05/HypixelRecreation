package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.ExtremeFocusAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.AttackService;

public final class WeaponPassives {
    public static final String CLEAVE = "CLEAVE";
    private static final double CLEAVE_RADIUS = 3;
    private static final double CLEAVE_MAX_SHARE = 0.5;
    private static final double CLEAVE_MIN_SHARE = 0.4;

    private WeaponPassives() {
    }

    /** Runs after a melee hit landed on {@code target}. */
    public static void afterMeleeHit(SkyBlockPlayer player, SkyBlockItem weapon, SkyBlockMob target, float damage, boolean critical) {
        player.getAbilityHandler().removeBuff(ExtremeFocusAbility.NEXT_HIT_BUFF);
        if (!weapon.hasComponent(AbilityComponent.class)
                || !weapon.getComponent(AbilityComponent.class).getAbilityIds().contains(CLEAVE)
                || target.getInstance() == null) return;

        for (SkyBlockMob mob : AbilityDamage.mobsWithin(target.getInstance(), target.getPosition(), CLEAVE_RADIUS)) {
            if (mob == target) continue;
            double share = cleaveShare(mob.getPosition().distance(target.getPosition()));
            AttackService.applyHit(player, mob, (float) (damage * share), critical);
        }
    }

    static double cleaveShare(double distance) {
        double reach = Math.min(1, distance / CLEAVE_RADIUS);
        return CLEAVE_MAX_SHARE - (CLEAVE_MAX_SHARE - CLEAVE_MIN_SHARE) * reach;
    }
}
