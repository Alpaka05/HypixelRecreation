package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.Entity;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.ClosestEntityRegionTarget;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class MobWitherSkeleton extends CrimsonIsleMob {
    private static final int SIGHT = 32;

    public MobWitherSkeleton() {
        super(CrimsonIsleMobDefinitions.WITHER_SKELETON, 12);
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(
                new LastEntityDamagerTarget(this, SIGHT),
                new ClosestEntityRegionTarget(this, SIGHT,
                        entity -> entity instanceof SkyBlockPlayer && hasLineOfSight(entity), definition.targetRegion()));
    }

    @Override
    public void attack(Entity target, boolean swingHand) {
        super.attack(target, swingHand);
        wither(target, 10 * 20);
    }
}
