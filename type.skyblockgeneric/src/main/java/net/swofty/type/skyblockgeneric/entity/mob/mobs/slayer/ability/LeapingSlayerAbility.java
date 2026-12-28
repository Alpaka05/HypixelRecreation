package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.EntityDamage;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.event.actions.player.mobdamage.PlayerActionDamagedAttacked;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.DamageIndicator;
import org.jetbrains.annotations.Nullable;

/**
 * What the Tarantula Broodfather and Sven Packmaster share: leaps, rapid healing while the boss
 * cannot reach anyone, and the slam that punishes standing still out of its reach.
 */
abstract class LeapingSlayerAbility extends SlayerAbilitySupport {
    static final int LEAP_TICKS = 14;

    private static final double GROUND_DRAG = 0.546;
    private static final double HORIZONTAL_AIR_DRAG = 0.91;
    private static final double GRAVITY = 0.08;
    private static final double MAX_LEAP = 20;

    /* Hypixel does not publish these. */
    private static final long IDLE_HEAL_DELAY_MS = 8_000L;
    private static final double IDLE_HEAL_PER_SECOND = 0.02;
    private static final int SLAM_AFTER_SECONDS = 6;
    private static final double SLAM_MIN_DISTANCE = 3.5;

    private volatile long lastDealtDamage = System.currentTimeMillis();
    private @Nullable Point bossBlock;
    private @Nullable Point targetBlock;
    private int bossStillSeconds;
    private int targetStillSeconds;

    /** Call once a second while the boss is free to move. */
    protected void keepPressure(SlayerBossMob boss) {
        if (System.currentTimeMillis() - lastDealtDamage > IDLE_HEAL_DELAY_MS) {
            heal(boss, maxHealth(boss) * IDLE_HEAL_PER_SECOND);
        }

        SkyBlockPlayer target = owner(boss);
        if (target == null) {
            return;
        }
        Point bossNow = boss.getPosition().asBlockVec();
        Point targetNow = target.getPosition().asBlockVec();
        bossStillSeconds = bossNow.equals(bossBlock) ? bossStillSeconds + 1 : 0;
        targetStillSeconds = targetNow.equals(targetBlock) ? targetStillSeconds + 1 : 0;
        bossBlock = bossNow;
        targetBlock = targetNow;

        if (Math.max(bossStillSeconds, targetStillSeconds) >= SLAM_AFTER_SECONDS
            && target.getDistance(boss) > SLAM_MIN_DISTANCE) {
            bossStillSeconds = 0;
            targetStillSeconds = 0;
            target.setVelocity(leapVelocity(target.getPosition(), boss.getPosition()));
            trueHit(boss, target, boss.getBaseStatistics().getOverall(ItemStatistic.DAMAGE));
        }
    }

    protected void hit(SkyBlockMob source, SkyBlockPlayer player, double damage) {
        if (damage <= 0 || player.isRemoved() || player.isDead()) {
            return;
        }
        lastDealtDamage = System.currentTimeMillis();
        PlayerActionDamagedAttacked.hit(source, player, damage);
    }

    /** True damage: only True Defense reduces it. */
    protected void trueHit(SkyBlockMob source, SkyBlockPlayer player, double damage) {
        if (damage <= 0 || player.isRemoved() || player.isDead()) {
            return;
        }
        lastDealtDamage = System.currentTimeMillis();
        double trueDefense = player.getStatistics().allStatistics().getOverall(ItemStatistic.TRUE_DEFENSE);
        float dealt = (float) afterTrueDefense(damage, trueDefense);
        player.damage(new EntityDamage(source, dealt));
        new DamageIndicator().damage(dealt).pos(player.getPosition()).critical(false).display(player.getInstance());
    }

    @Override
    public void onMeleeHit(SlayerBossMob boss, SkyBlockPlayer target) {
        lastDealtDamage = System.currentTimeMillis();
    }

    protected static double afterTrueDefense(double damage, double trueDefense) {
        return damage * 100D / (100D + Math.max(0D, trueDefense));
    }

    protected static void leap(SkyBlockMob mob, Point to) {
        mob.getVanillaNavigator().stop();
        mob.setVelocity(leapVelocity(mob.getPosition(), to));
    }

    /** Velocity in blocks per second that carries a mob from one point to another in {@link #LEAP_TICKS}. */
    static Vec leapVelocity(Point from, Point to) {
        Vec flat = new Vec(to.x() - from.x(), 0, to.z() - from.z());
        double distance = Math.min(MAX_LEAP, flat.length());
        // The first tick still rubs along the ground, the rest of the way is air drag.
        double travelled = 1 + GROUND_DRAG * (1 - Math.pow(HORIZONTAL_AIR_DRAG, LEAP_TICKS - 1)) / (1 - HORIZONTAL_AIR_DRAG);
        double perTick = distance / travelled;
        double climb = Math.max(0, to.y() - from.y());
        double upPerTick = Math.clamp(Math.sqrt(2 * GRAVITY * (climb + 1.2)), 0.5, 1.4);
        Vec horizontal = distance < 0.01 ? Vec.ZERO : flat.normalize().mul(perTick * 20);
        return horizontal.withY(upPerTick * 20);
    }

    protected static int tier(SlayerBossMob boss) {
        return boss.getProfile().tier().tier().number();
    }

    protected static double maxHealth(SlayerBossMob boss) {
        return boss.getBaseStatistics().getOverall(ItemStatistic.HEALTH);
    }

    /** Cuts a hit so that it stops at {@code floor} health instead of skipping a phase. */
    protected static float stopAt(SlayerBossMob boss, float amount, double floor) {
        return (float) Math.min(amount, Math.max(0D, boss.getHealth() - floor));
    }
}
