package net.swofty.type.skyblockgeneric.potion.handler;

import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Effects that last for a while and are kept by {@link ActiveEffectService}. */
public class StatBuffHandler implements PotionEffectHandler {

    private final PotionEffectType effectType;

    public StatBuffHandler(PotionEffectType effectType) {
        this.effectType = effectType;
    }

    @Override
    public void applyToPlayer(SkyBlockPlayer player, ActiveEffect effect) {
        ActiveEffectService.apply(player, effect);
    }

    @Override
    public void applyToMob(SkyBlockMob mob, ActiveEffect effect, double distance) {
        if (effectType == PotionEffectType.STUN) mob.stun(750 + 250L * effect.level());
    }

    @Override
    public boolean affectsMobs() {
        return effectType == PotionEffectType.STUN;
    }

    @Override
    public boolean affectsOtherPlayers() {
        return true;
    }
}
