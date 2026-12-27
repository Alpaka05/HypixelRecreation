package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.ai.target.ClosestEntityTarget;
import net.minestom.server.utils.time.TimeUnit;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.ai.FireballBurstGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.KeepDistanceGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaMeleeAttackGoal;
import net.swofty.type.skyblockgeneric.entity.mob.ai.VanillaRandomStrollGoal;

/** How the Inferno Demonlord and its demons move and attack. They only go for the quest's owner. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class InfernoDemonlordBehaviour {
    private static final double FIREBALL_RANGE = 10;
    private static final double FIREBALL_KNOCKBACK = 4;
    /** An immune demon stays this far from its target. */
    private static final double RETREAT_DISTANCE = 5;

    /** The boss shoots fireballs without a break. They only push; Immolate does the damage. */
    static List<GoalSelector> bossGoals(SkyBlockMob boss) {
        return List.of(
            new FireballBurstGoal(boss, FIREBALL_RANGE, Integer.MAX_VALUE, 10, 10, 0.9, (player, direction) ->
                player.setVelocity(player.getVelocity().add(new Vec(direction.x(), 0, direction.z()).normalize().mul(FIREBALL_KNOCKBACK)))),
            new VanillaMeleeAttackGoal(boss, 1.8, 16, TimeUnit.SERVER_TICK),
            new VanillaRandomStrollGoal(boss, 12)
        );
    }

    static List<GoalSelector> demonGoals(InfernoDemonMob demon) {
        return List.of(
            new KeepDistanceGoal(demon, RETREAT_DISTANCE, demon::isImmune),
            new VanillaMeleeAttackGoal(demon, 1.8, 16, TimeUnit.SERVER_TICK),
            new VanillaRandomStrollGoal(demon, 12)
        );
    }

    static List<TargetSelector> ownerOnly(SkyBlockMob mob, Supplier<UUID> owner) {
        return List.of(new ClosestEntityTarget(mob, 32, entity -> entity.getUuid().equals(owner.get())));
    }
}
