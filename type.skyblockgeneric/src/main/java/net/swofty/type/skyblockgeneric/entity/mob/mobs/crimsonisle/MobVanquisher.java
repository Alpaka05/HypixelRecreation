package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle;

import net.kyori.adventure.key.Key;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.entity.ai.target.LastEntityDamagerTarget;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FireballBurstGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;
import net.swofty.type.skyblockgeneric.entity.mob.impl.CrimsonIsleMobDefinitions;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

/** Has no home region: a kill anywhere on the island can call one, see {@code ActionVanquisherSpawn}. */
public class MobVanquisher extends CrimsonIsleMob {
    private static final int SIGHT = 16;

    public MobVanquisher() {
        super(CrimsonIsleMobDefinitions.VANQUISHER, 0);
    }

    @Override
    public List<GoalSelector> getGoalSelectors() {
        return List.of(
                new FireballBurstGoal(this, SIGHT, 1, 1, 40, 0.9,
                        EntityType.WITHER_SKULL, Key.key("entity.wither.shoot"), true),
                new VanillaRandomStrollGoal(this, 8));
    }

    @Override
    public List<TargetSelector> getTargetSelectors() {
        return List.of(
                new LastEntityDamagerTarget(this, SIGHT),
                new ClosestEntityTarget(this, SIGHT, entity -> entity instanceof SkyBlockPlayer));
    }
}
