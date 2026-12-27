package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.kyori.adventure.key.Key;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.ClosestEntityRegionTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FireballBurstGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class MobGhast extends CrimsonGhastMob {
    public MobGhast() {
        super(CrimsonIsleMobDefinitions.GHAST, 8);
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(
                new FireballBurstGoal(this, SIGHT, 1, 1, 60, 1,
                        EntityType.FIREBALL, Key.key("entity.ghast.shoot"), true),
                drift());
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(
                new LastEntityDamagerTarget(this, SIGHT),
                new ClosestEntityRegionTarget(this, SIGHT, entity -> entity instanceof SkyBlockPlayer,
                        definition.targetRegion()));
    }
}
