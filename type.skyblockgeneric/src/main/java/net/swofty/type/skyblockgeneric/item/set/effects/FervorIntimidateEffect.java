package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.item.set.impl.SetHitType;
import net.swofty.type.skyblockgeneric.utility.AbilityDamage;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class FervorIntimidateEffect extends ArmorSetEffect {
    private static final double CHANCE = 0.5;
    private static final int MOBS = 3;
    private static final double RANGE = 10;

    @Override
    public String getName() { return "Intimidate"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Attacking a mob has a <red>50%</red> chance to direct", "aggro from 3 mobs to you.");
    }

    @Override
    public void onMobHit(ArmorSetContext context, SkyBlockMob mob, float damage, SetHitType hitType) {
        if (mob.getInstance() == null || ThreadLocalRandom.current().nextDouble() >= CHANCE) return;
        AbilityDamage.nearbyMobs(mob.getInstance(), context.player().getPosition(), RANGE).stream()
                .filter(nearby -> nearby.getTarget() != context.player())
                .limit(MOBS)
                .forEach(nearby -> nearby.setTarget(context.player()));
    }
}
