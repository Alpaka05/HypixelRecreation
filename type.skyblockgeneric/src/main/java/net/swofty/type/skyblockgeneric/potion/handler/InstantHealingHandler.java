package net.swofty.type.skyblockgeneric.potion.handler;

import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Healing, which works for a few seconds, and Stamina, which works at once. Both hurt the undead. */
public class InstantHealingHandler implements PotionEffectHandler {
    private final PotionEffectType effectType;

    public InstantHealingHandler(PotionEffectType effectType) {
        this.effectType = effectType;
    }

    @Override
    public void applyToPlayer(SkyBlockPlayer player, ActiveEffect effect) {
        if (effectType == PotionEffectType.HEALING) {
            ActiveEffectService.apply(player, effect);
            return;
        }
        player.heal((float) effect.staminaHealth());
        player.setMana((float) Math.min(player.getMaxMana(), player.getMana() + effect.staminaMana()));
    }

    @Override
    public void applyToMob(SkyBlockMob mob, ActiveEffect effect, double distance) {
        double healAmount = (effectType == PotionEffectType.STAMINA ? effect.staminaHealth()
                : effect.healingPerSecond() * effectType.getBaseSecondsDuration()) * getDistanceModifier(distance);

        if (isUndeadMob(mob)) {
            mob.damage(new Damage(DamageType.MAGIC, null, null, null, (float) healAmount));
        } else {
            float maxHealth = (float) mob.getAttributeValue(Attribute.MAX_HEALTH);
            mob.setHealth(Math.min(maxHealth, mob.getHealth() + (float) healAmount));
        }
    }

    @Override
    public boolean affectsMobs() {
        return true;
    }

    @Override
    public boolean affectsOtherPlayers() {
        return true;
    }

    private boolean isUndeadMob(SkyBlockMob mob) {
        String mobName = mob.getEntityType().name().toLowerCase();
        return mobName.contains("zombie") ||
               mobName.contains("skeleton") ||
               mobName.contains("wither") ||
               mobName.contains("phantom");
    }
}
