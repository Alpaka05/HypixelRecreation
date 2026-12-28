package net.swofty.type.skyblockgeneric.entity.mob.mobs.spooky;

import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.instance.Instance;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FlyingStrollGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.SpookyMobDefinitions;
import net.swofty.type.skyblockgeneric.seasonal.spooky.SpookyFestival;

import java.util.List;

/** Flies around the Village during the festival or whenever a Bat Firework is launched, but never for long. */
public class MobBatPinata extends SpookyFestivalMob {
    private static final int LIFETIME_TICKS = 30 * 20;

    public MobBatPinata() {
        super(SpookyMobDefinitions.BAT_PINATA);
        setNoGravity(true);
    }

    @Override
    public boolean canPopulate(Instance instance) {
        return SpookyFestival.isActive();
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(new FlyingStrollGoal(this, 8, 0.2, SpookyMobDefinitions.BAT_PINATA.targetRegion()));
    }

    @Override
    protected boolean hasOutstayed() {
        return getAliveTicks() >= LIFETIME_TICKS;
    }
}
