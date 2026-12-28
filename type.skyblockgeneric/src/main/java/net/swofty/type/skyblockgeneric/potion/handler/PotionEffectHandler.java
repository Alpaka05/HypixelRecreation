package net.swofty.type.skyblockgeneric.potion.handler;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Interface for handling potion effect application.
 * Each effect type can have a custom handler for special behavior.
 */
public interface PotionEffectHandler {

    /** The effect carries its duration, already extended by Alchemy and pets. */
    void applyToPlayer(SkyBlockPlayer player, ActiveEffect effect);

    default void applySplashToPlayer(SkyBlockPlayer player, ActiveEffect effect, double distance) {
        applyToPlayer(player, effect.withRemaining((long) (effect.remainingMs() * getDistanceModifier(distance))));
    }

    default void applyToMob(SkyBlockMob mob, ActiveEffect effect, double distance) {
    }

    /**
     * Whether this effect affects mobs when splashed
     */
    default boolean affectsMobs() {
        return false;
    }

    /**
     * Whether this effect can be applied to other players when splashed
     */
    default boolean affectsOtherPlayers() {
        return true;
    }

    /**
     * Calculate distance modifier for splash potions.
     * Closer = stronger effect.
     */
    default double getDistanceModifier(double distance) {
        // At distance 0: 100%, at distance 4: 25%
        double modifier = 1.0 - (distance / 4.0 * 0.75);
        return Math.max(0.25, Math.min(1.0, modifier));
    }
}
