package net.swofty.type.skyblockgeneric.potion.handler;

import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.potion.Potion;
import net.minestom.server.potion.PotionEffect;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.potion.PotionEffectType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Handler for debuff potions (Weakness, Slowness, Poison).
 * Applies negative stat modifiers and visual effects.
 */
public class DebuffHandler implements PotionEffectHandler {

    private final PotionEffectType effectType;

    public DebuffHandler(PotionEffectType effectType) {
        this.effectType = effectType;
    }

    @Override
    public void applyToPlayer(SkyBlockPlayer player, int level, long durationMs) {
        // Apply stat debuff
        ItemStatistics stats = effectType.getStatistics(level);
        if (!stats.getStatisticsBase().isEmpty() ||
            !stats.getStatisticsAdditive().isEmpty() ||
            !stats.getStatisticsMultiplicative().isEmpty()) {

            TemporaryStatistic tempStat = TemporaryStatistic.builder()
                    .withStatistics(stats)
                    .withExpirationInMs(durationMs)
                    .withDisplayName(effectType.getLevelDisplay(level))
                    .withDisplayColor(effectType.getColor())
                    .build();

            player.getStatistics().boostStatistic(tempStat);
        }

        // Apply Minestom visual effect if available
        @Nullable PotionEffect minestomEffect = effectType.getMinestomEffect();
        if (minestomEffect != null) {
            int durationTicks = (int) (durationMs / 50);
            byte amplifier = (byte) Math.max(0, level - 1);
            player.addEffect(new Potion(minestomEffect, amplifier, durationTicks));
        }

        poison(player, level, durationMs);
    }

    @Override
    public void applyToMob(SkyBlockMob mob, int level, long durationMs, double distance) {
        double modifier = getDistanceModifier(distance);
        long adjustedDuration = (long) (durationMs * modifier);

        // Apply Minestom visual effect
        @Nullable PotionEffect minestomEffect = effectType.getMinestomEffect();
        if (minestomEffect != null) {
            int durationTicks = (int) (adjustedDuration / 50);
            byte amplifier = (byte) Math.max(0, level - 1);
            mob.addEffect(new Potion(minestomEffect, amplifier, durationTicks));
        }
        poison(mob, level, adjustedDuration);
    }

    /** Runs on the victim's own scheduler, so it ends with the entity. */
    private void poison(LivingEntity victim, int level, long durationMs) {
        float damage = (float) effectType.getPoisonDamagePerSecond(level);
        if (damage <= 0) return;

        AtomicLong secondsLeft = new AtomicLong(durationMs / 1000);
        victim.scheduler().scheduleTask(() -> {
            if (victim.isDead() || secondsLeft.getAndDecrement() <= 0) return TaskSchedule.stop();
            float dealt = victim instanceof SkyBlockPlayer player
                    ? (float) (damage * AccessoryEffects.poisonDamageMultiplier(player)) : damage;
            victim.damage(new Damage(DamageType.MAGIC, null, null, null, dealt));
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
