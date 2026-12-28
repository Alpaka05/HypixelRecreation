package net.swofty.type.skyblockgeneric.potion.handler;

import java.util.concurrent.atomic.AtomicLong;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.ActiveEffect;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** Weakness, Slowness, Poison and the like, on whoever drinks them and on mobs. */
public class DebuffHandler implements PotionEffectHandler {
    private final PotionEffectType effectType;

    public DebuffHandler(PotionEffectType effectType) {
        this.effectType = effectType;
    }

    @Override
    public void applyToPlayer(SkyBlockPlayer player, ActiveEffect effect) {
        ActiveEffectService.apply(player, effect);
    }

    @Override
    public void applyToMob(SkyBlockMob mob, ActiveEffect effect, double distance) {
        long duration = (long) (effect.remainingMs() * getDistanceModifier(distance));
        PotionEffect vanilla = effectType.getMinestomEffect();
        if (vanilla != null) {
            mob.addEffect(new Potion(vanilla, effectType.getVanillaAmplifier(effect.level()), (int) (duration / 50)));
        }
        double speed = -effect.statistics().getBase(ItemStatistic.SPEED);
        if (speed > 0) mob.slow(Math.min(100, speed), duration);
        poison(mob, effect.level(), duration);
    }

    /** Runs on the mob's own scheduler, so it ends with the mob. */
    private void poison(SkyBlockMob mob, int level, long durationMs) {
        float damage = (float) effectType.getPoisonDamagePerSecond(level);
        if (damage <= 0) return;

        AtomicLong secondsLeft = new AtomicLong(durationMs / 1000);
        mob.scheduler().scheduleTask(() -> {
            if (mob.isDead() || secondsLeft.getAndDecrement() <= 0) return TaskSchedule.stop();
            mob.damage(new Damage(DamageType.MAGIC, null, null, null, damage));
            return TaskSchedule.seconds(1);
        }, TaskSchedule.seconds(1));
    }

    @Override
    public boolean affectsMobs() {
        return true;
    }

    @Override
    public boolean affectsOtherPlayers() {
        return false;
    }
}
