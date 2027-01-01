package net.swofty.type.skyblockgeneric.utility;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.registry.RegistryKey;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetEffectDispatcher;
import net.swofty.type.skyblockgeneric.item.handlers.ability.abilities.CreeperVeilAbility;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class AttackService {
    public static final int EXTRA_HIT_DELAY_TICKS = 5;
    public static final double MAX_MELEE_FEROCITY_DISTANCE = 6D;
    public static final double MAX_FEROCITY = 500D;

    private AttackService() {
    }

    public static boolean applyHit(SkyBlockPlayer attacker, SkyBlockMob target, float damage, boolean critical) {
        return applyHit(attacker, target, damage, critical, HitType.OTHER);
    }

    public static boolean applyHit(SkyBlockPlayer attacker, SkyBlockMob target, float damage, boolean critical, HitType hitType) {
        RegistryKey<DamageType> type = hitType == HitType.PROJECTILE ? DamageType.ARROW : DamageType.PLAYER_ATTACK;
        return applyHit(attacker, target, damage, critical, hitType, type, attacker);
    }

    /** Ability damage: never critical and without the knockback of a melee hit. */
    public static boolean applyMagicHit(SkyBlockPlayer attacker, SkyBlockMob target, float damage) {
        return applyHit(attacker, target, damage, false, HitType.OTHER, DamageType.MAGIC, null);
    }

    private static boolean applyHit(SkyBlockPlayer attacker, SkyBlockMob target, float baseDamage, boolean critical,
                                    HitType hitType, RegistryKey<DamageType> type, @Nullable Entity knockbackSource) {
        if (target.isRemoved() || target.isDead() || CreeperVeilAbility.isVeiled(attacker)) return false;
        float damage = (float) (baseDamage * target.getDamageTakenMultiplier());

        Instance instance = target.getInstance();
        Pos position = target.getPosition();
        boolean applied = target.damage(hitType.mark(new Damage(
                type,
                knockbackSource,
                attacker,
                attacker.getPosition(),
                damage
        )));
        if (!applied) return false;

        String entityName = target.getEntityType().name().toLowerCase(Locale.ROOT).replace("minecraft:", "");
        attacker.playSound(
                Sound.sound(Key.key("entity." + entityName + ".hurt"), Sound.Source.PLAYER, 1f, 1f),
                Sound.Emitter.self()
        );
        if (instance != null) {
            new DamageIndicator()
                    .damage(damage)
                    .pos(position)
                    .critical(critical)
                    .display(instance);
        }
        return true;
    }

    public static void scheduleExtraHits(SkyBlockPlayer attacker, SkyBlockMob target,
                                         float damage, boolean critical, double ferocity) {
        scheduleExtraHits(attacker, target, damage, critical, ferocity, DamageType.PLAYER_ATTACK);
    }

    public static void scheduleExtraHits(SkyBlockPlayer attacker, SkyBlockMob target, float damage,
                                         boolean critical, double ferocity, RegistryKey<DamageType> type) {
        double effectiveFerocity = Math.max(0D, Math.min(MAX_FEROCITY, ferocity));
        if (target instanceof SlayerBossMob boss) effectiveFerocity *= boss.getAbility().ferocityMultiplier();
        int extraHits = calculateExtraHits(effectiveFerocity, ThreadLocalRandom.current().nextDouble(100D));

        if (extraHits > 0) ArmorSetEffectDispatcher.onFerocity(attacker, target);
        for (int hit = 0; hit < extraHits; hit++) {
            int delay = EXTRA_HIT_DELAY_TICKS * (hit + 1);
            MinecraftServer.getSchedulerManager().scheduleTask(
                    () -> applyHit(attacker, target, damage, critical, HitType.OTHER, type, attacker),
                    TaskSchedule.tick(delay),
                    TaskSchedule.stop()
            );
        }
    }

    public static int calculateExtraHits(double ferocity, double chanceRoll) {
        double effectiveFerocity = Math.max(0D, Math.min(MAX_FEROCITY, ferocity));
        int extraHits = (int) (effectiveFerocity / 100D);
        double remainingChance = effectiveFerocity % 100D;
        if (remainingChance > 0D && chanceRoll < remainingChance) {
            extraHits++;
        }
        return extraHits;
    }
}
