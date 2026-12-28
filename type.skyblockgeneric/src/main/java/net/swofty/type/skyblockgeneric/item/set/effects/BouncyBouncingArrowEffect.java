package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.utility.AttackService;
import net.swofty.type.skyblockgeneric.utility.HitType;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class BouncyBouncingArrowEffect extends ArmorSetEffect {
    private static final double RANGE = 10;

    @Override
    public String getName() { return "Bouncing Arrow"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Your arrows have a <e>25% <7>chance to",
                "bounce to another target after it",
                "hits something.");
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType != SetHitType.ARROW || mob.getInstance() == null || ThreadLocalRandom.current().nextInt(4) != 0) return;
        AbilityDamage.mobsWithin(mob.getInstance(), mob.getPosition(), RANGE).stream()
                .filter(other -> other != mob)
                .min(Comparator.comparingDouble(other -> other.getPosition().distanceSquared(mob.getPosition())))
                .ifPresent(other -> AttackService.applyHit(context.player(), other, damage, false, HitType.PROJECTILE));
    }
}
