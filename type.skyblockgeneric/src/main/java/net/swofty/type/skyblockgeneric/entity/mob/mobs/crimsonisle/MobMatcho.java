package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.instance.Instance;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.entity.mob.impl.MobPlayerSkin;

import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.VolcanoEruption;

import java.util.List;

/** Lands across the island while the volcano erupts. Stands still until someone hits it. */
public class MobMatcho extends CrimsonIsleMob implements MobPlayerSkin {
    public MobMatcho() {
        super(CrimsonIsleMobDefinitions.MATCHO, 0);
    }

    @Override
    public List<Populator> getPopulators() {
        return List.of(
                new Populator(RegionType.CRIMSON_FIELDS, 2),
                new Populator(RegionType.BURNING_DESERT, 2),
                new Populator(RegionType.MYSTIC_MARSH, 2),
                new Populator(RegionType.THE_WASTELAND, 2));
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return VolcanoEruption.isErupting(System.currentTimeMillis());
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new VanillaMeleeAttackGoal(this, 1.6, 20, TimeUnit.SERVER_TICK));
    }

    @Override
    public String getSkinTexture() {
        return null;
    }

    @Override
    public String getSkinSignature() {
        return null;
    }
}
