package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

public interface SeaCreatureAbility {
    SeaCreatureAbility NONE = new SeaCreatureAbility() {
    };

    default void tick(SeaCreatureMob mob) {
    }

    default void onDeath(SeaCreatureMob mob) {
    }

    default boolean isInvulnerable() {
        return false;
    }

    default boolean dropsLoot() {
        return true;
    }
}
