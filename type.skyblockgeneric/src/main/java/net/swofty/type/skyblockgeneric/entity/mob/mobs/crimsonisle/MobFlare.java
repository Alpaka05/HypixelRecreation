package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.kyori.adventure.key.Key;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.swofty.type.skyblockgeneric.entity.mob.MobPart;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FireballBurstGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;

import java.util.List;

/** Three stacked blazes with one health pool: a sentry that neither moves, turns nor takes knockback. */
public class MobFlare extends CrimsonIsleMob {
    public MobFlare() {
        super(CrimsonIsleMobDefinitions.FLARE, 12);
    }

    @Override
    public void onSpawn() {
        stack(new MobPart(EntityType.BLAZE, this), new MobPart(EntityType.BLAZE, this));
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new FireballBurstGoal(this, 12, 1, 6, 40, 0.9,
                EntityType.FIREBALL, Key.key("entity.blaze.shoot"), false));
    }

    @Override
    public void takeKnockback(float strength, double x, double z) {
    }

    @Override
    public boolean isGrappleable() {
        return false;
    }

    @Override
    public boolean hasCollision() {
        return false;
    }
}
