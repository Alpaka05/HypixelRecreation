package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityDamage;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class SkeletonHatEffect extends ArmorSetEffect {
    @Override
    public String getName() { return ""; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Your arrows have a <a>20% <7>chance to",
                "explode on impact dealing <c>50 <7>base",
                "Magic Damage to enemies within <a>8",
                "blocks.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (hitType != SetHitType.ARROW || mob.getInstance() == null || ThreadLocalRandom.current().nextInt(5) != 0) return;
        double magicDamage = AbilityDamage.initial(context.player(), 50, 0);
        AbilityDamage.mobsWithin(mob.getInstance(), mob.getPosition(), 8)
                .forEach(target -> AbilityDamage.hit(context.player(), target, magicDamage));
    }
}
