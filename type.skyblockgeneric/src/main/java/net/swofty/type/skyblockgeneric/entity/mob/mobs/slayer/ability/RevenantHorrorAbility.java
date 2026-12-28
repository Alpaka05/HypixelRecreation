package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.minestom.server.color.Color;
import net.minestom.server.component.DataComponents;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryStatistic;

/** Revenant Horror I to IV: Life Drain, from II Pestilence, from III Enrage. */
final class RevenantHorrorAbility extends ZombieSlayerAbility {
    static final int MAD_AT_TICKS = 40 * 20;
    static final int ENRAGED_AT_TICKS = MAD_AT_TICKS + 5 * 20;
    static final int CALM_AT_TICKS = ENRAGED_AT_TICKS + 12 * 20;
    private static final double PESTILENCE_DEFENSE_MULTIPLIER = 0.75D;
    // Hypixel does not publish the numbers below.
    private static final int LIFE_DRAIN_INTERVAL_TICKS = 60;
    private static final double LIFE_DRAIN_RANGE = 10D;
    private static final double PESTILENCE_RANGE = 5D;
    private static final double PESTILENCE_DAMAGE_SHARE = 0.25D;
    private static final double ENRAGED_DAMAGE_MULTIPLIER = 3D;
    private static final double ENRAGED_SPEED_MULTIPLIER = 1.2D;
    private static final double HIT_SPEED_MULTIPLIER = 1.2D;
    private static final long HIT_SPEED_DURATION_MS = 1_500L;

    private int ticks;
    private volatile boolean enraged;
    private volatile long speedBoostUntil;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        super.onSpawn(boss);
        boss.setHelmet(revenantHead());
        boss.setChestplate(ItemStack.of(Material.DIAMOND_CHESTPLATE));
        boss.setLeggings(glowing(Material.CHAINMAIL_LEGGINGS));
        boss.setBoots(ItemStack.of(Material.DIAMOND_BOOTS));
        boss.setItemInMainHand(glowing(Material.DIAMOND_HOE));

        int tier = boss.getProfile().tier().tier().number();
        repeating(boss, LIFE_DRAIN_INTERVAL_TICKS, LIFE_DRAIN_INTERVAL_TICKS, () -> lifeDrain(boss));
        if (tier >= 2) {
            repeating(boss, 20, 20, () -> pestilence(boss));
        }
        repeating(boss, 5, 5, () -> {
            ticks += 5;
            if (tier >= 3) {
                updateEnrage(boss);
            }
            updateSpeed(boss);
        });
    }

    @Override
    public void onDamaged(SlayerBossMob boss, Damage damage, float appliedDamage) {
        speedBoostUntil = System.currentTimeMillis() + HIT_SPEED_DURATION_MS;
    }

    @Override
    public double meleeDamage(double bossDamage) {
        return bossDamage * damageMultiplier();
    }

    private double damageMultiplier() {
        return enraged ? ENRAGED_DAMAGE_MULTIPLIER : 1D;
    }

    private void lifeDrain(SlayerBossMob boss) {
        nearbyPlayers(boss, LIFE_DRAIN_RANGE).forEach(player -> {
            float before = player.getHealth();
            hurtThroughDefense(boss, player, boss.getProfile().tier().bossDamage() * damageMultiplier());
            healBoss(boss, Math.max(0, before - player.getHealth()));
        });
        particles(boss, Particle.SOUL, 0.7f, 12);
    }

    private void pestilence(SlayerBossMob boss) {
        nearbyPlayers(boss, PESTILENCE_RANGE).forEach(player -> {
            player.getStatistics().boostStatistic(TemporaryStatistic.builder()
                .withStatistics(ItemStatistics.builder()
                    .withMultiplicative(ItemStatistic.DEFENSE, PESTILENCE_DEFENSE_MULTIPLIER).build())
                .withExpirationInMs(950)
                .build());
            hurtThroughDefense(boss, player,
                boss.getProfile().tier().bossDamage() * PESTILENCE_DAMAGE_SHARE * damageMultiplier());
        });
        particles(boss, Particle.ASH, 1.2f, 20);
    }

    private void updateEnrage(SlayerBossMob boss) {
        boolean nowEnraged = isEnraged(ticks);
        if (nowEnraged == enraged) {
            return;
        }
        enraged = nowEnraged;
        boss.setChestplate(nowEnraged
            ? ItemStack.builder(Material.LEATHER_CHESTPLATE)
                .set(DataComponents.DYED_COLOR, new Color(255, 0, 0)).build()
            : ItemStack.of(Material.DIAMOND_CHESTPLATE));
    }

    private void updateSpeed(SlayerBossMob boss) {
        double speed = boss.getBaseStatistics().getOverall(ItemStatistic.SPEED) / 1000D * 2.5D;
        if (enraged) {
            speed *= ENRAGED_SPEED_MULTIPLIER;
        }
        if (System.currentTimeMillis() < speedBoostUntil) {
            speed *= HIT_SPEED_MULTIPLIER;
        }
        boss.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(speed);
    }

    /** Mad after 40 s, which changes nothing yet, enraged 5 s later for 12 s, then from the start again. */
    static boolean isEnraged(int ticksAlive) {
        return ticksAlive % CALM_AT_TICKS >= ENRAGED_AT_TICKS;
    }
}
