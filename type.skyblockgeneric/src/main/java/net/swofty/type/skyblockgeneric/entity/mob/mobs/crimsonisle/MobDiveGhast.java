package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.ai.ClosestEntityRegionTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.DiveAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public class MobDiveGhast extends CrimsonGhastMob {
    public MobDiveGhast() {
        super(CrimsonIsleMobDefinitions.DIVE_GHAST, 6);
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new DiveAttackGoal(this), drift());
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(new ClosestEntityRegionTarget(this, SIGHT, entity -> entity instanceof SkyBlockPlayer player
                && !player.hasTalisman(ItemType.NETHERRACK_LOOKING_SUNSHADE), definition.targetRegion()));
    }
}
