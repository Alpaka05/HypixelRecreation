package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.entity.Player;
import org.jetbrains.annotations.Nullable;

/**
 * What a sea creature does besides walking up and hitting. Every caught creature gets its own
 * instance, so implementations may keep state.
 */
public interface SeaCreatureAbility {
    SeaCreatureAbility NONE = new SeaCreatureAbility() {
    };

    default void tick(SeaCreatureMob mob) {
    }

    default void onDamaged(SeaCreatureMob mob) {
    }

    default void onKilled(SeaCreatureMob mob) {
    }

    /** Whether a hit by {@code attacker} bounces off. */
    default boolean blocksDamage(SeaCreatureMob mob, @Nullable Player attacker) {
        return false;
    }

    default boolean dropsLoot() {
        return true;
    }

    default double damageMultiplier(SeaCreatureMob mob) {
        return 1D;
    }
}
