package net.swofty.type.skyblockgeneric.potion.handler;

import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Handler for base potions that have no effect (Awkward, Thick, Mundane, Water).
 */
public class NoOpHandler implements PotionEffectHandler {

    public static final NoOpHandler INSTANCE = new NoOpHandler();

    @Override
    public void applyToPlayer(SkyBlockPlayer player, ActiveEffect effect) {
        // No effect
    }

    @Override
    public boolean affectsOtherPlayers() {
        return false;
    }

    @Override
    public boolean affectsMobs() {
        return false;
    }
}
