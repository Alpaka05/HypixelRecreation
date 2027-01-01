package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.entity.metadata.animal.tameable.WolfMeta;
import net.minestom.server.entity.metadata.animal.tameable.WolfVariant;
import net.minestom.server.particle.Particle;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Sven Packmaster (Wolf slayer), after Hypixel's mechanics as of late 2026:
 * <ul>
 *   <li><b>Maul</b>: hurts everyone close by once a second, with true damage from II.</li>
 *   <li><b>Bloodfrenzy</b>: stacks that strengthen the rest, see {@link Bloodfrenzy}.</li>
 *   <li><b>Ferocious Charge</b>: stands still for two seconds, then lunges.</li>
 *   <li><b>Howl</b> (III+): stands still and hurts everyone in a growing radius for three seconds.</li>
 *   <li><b>Call the Alpha Pups</b>: at half health; every living pup takes a quarter off the damage
 *       the boss receives, so on IV it is immune until one dies.</li>
 *   <li>V replaces the last three with {@link AlphaCouncil}.</li>
 * </ul>
 */
public final class SvenPackmasterAbility extends LeapingSlayerAbility {
    static final double[] TRUE_DAMAGE = {0, 10, 50, 200, 400};

    private static final double RESISTANCE_PER_PUP = 0.25;
    private static final int CHARGE_WINDUP_TICKS = 40;
    private static final int HOWL_TICKS = 60;
    private static final long PUP_RECALL_MS = 15_000L;
    /* Hypixel does not publish these. */
    private static final double MAUL_RANGE = 3.5;
    private static final int HOWL_INTERVAL_TICKS = 300;
    private static final double PUP_HEALTH_SHARE = 0.05;

    private final Bloodfrenzy frenzy = new Bloodfrenzy();
    private final List<AlphaWolfMob> pups = new CopyOnWriteArrayList<>();
    private WolfAttacks attacks;
    private @Nullable AlphaCouncil council;
    private volatile boolean pupsCalled;
    private volatile long lastPupDeath;
    private volatile boolean howling;
    private boolean busy;
    private int untilCharge = 100;
    private int untilHowl = HOWL_INTERVAL_TICKS;

    @Override
    public void onSpawn(SlayerBossMob boss) {
        int tier = tier(boss);
        attacks = new WolfAttacks(boss, this);
        boss.editEntityMeta(WolfMeta.class, meta -> {
            meta.setVariant(tier >= 5 ? WolfVariant.SNOWY : WolfVariant.PALE);
            meta.setAngerTime(Long.MAX_VALUE);
        });

        repeating(boss, 20, 20, () -> everySecond(boss, tier));
        if (tier >= 5) {
            council = new AlphaCouncil(boss, this, attacks);
            council.start();
        } else {
            repeating(boss, 5, 5, () -> chooseAttack(boss, tier));
        }
    }

    @Override
    public boolean isImmuneToRanged() {
        return true;
    }

    @Override
    public float modifyIncomingDamage(SlayerBossMob boss, Damage damage, float amount) {
        if (damage.getType().equals(DamageType.MAGIC)) {
            return 0F;
        }
        if (council != null) {
            return council.modifyIncomingDamage(amount);
        }
        float reduced = (float) (amount * damageTaken(livingPups()));
        double half = maxHealth(boss) * 0.5;
        if (!pupsCalled && boss.getHealth() - reduced <= half) {
            pupsCalled = true;
            delayed(boss, 1, () -> callPups(boss));
            return stopAt(boss, reduced, half);
        }
        return reduced;
    }

    @Override
    public String timerPrefix() {
        return council == null ? "" : council.timerPrefix();
    }

    @Override
    public void onDeath(SlayerBossMob boss) {
        pups.forEach(AlphaWolfMob::despawnQuietly);
        pups.clear();
        if (council != null) {
            council.end();
        }
    }

    /**
     * ME SMASH HEAD: takes half of the Bloodfrenzy and stops a Howl.
     *
     * @return the Bloodfrenzy stacks taken
     */
    public int smash(SlayerBossMob boss) {
        howling = false;
        int removed = frenzy.halve();
        updateSpeed(boss);
        return removed;
    }

    static double damageTaken(int livingPups) {
        return Math.max(0, 1 - RESISTANCE_PER_PUP * livingPups);
    }

    void addFrenzy(SlayerBossMob boss, int stacks) {
        frenzy.add(stacks);
        updateSpeed(boss);
    }

    Bloodfrenzy frenzy() {
        return frenzy;
    }

    List<AlphaWolfMob> pups() {
        return pups;
    }

    private void updateSpeed(SlayerBossMob boss) {
        double base = boss.getBaseStatistics().getOverall(ItemStatistic.SPEED) / 400;
        boss.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue(base + frenzy.speedBonus());
    }

    private void everySecond(SlayerBossMob boss, int tier) {
        if (!boss.isFrozen()) {
            keepPressure(boss);
        }
        double damage = boss.getBaseStatistics().getOverall(ItemStatistic.DAMAGE) * frenzy.maulMultiplier();
        Pos centre = council == null ? boss.getPosition() : council.maulCentre();
        for (SkyBlockPlayer player : WolfAttacks.playersNear(boss.getInstance(), centre, MAUL_RANGE)) {
            boss.swingMainHand();
            hit(boss, player, damage);
            trueHit(boss, player, TRUE_DAMAGE[tier - 1]);
        }
        if (council == null && pupsCalled && !pups.isEmpty() && livingPups() == 0
            && System.currentTimeMillis() - lastPupDeath >= PUP_RECALL_MS) {
            callPups(boss);
        }
    }

    private void chooseAttack(SlayerBossMob boss, int tier) {
        if (busy) {
            return;
        }
        untilCharge -= 5;
        untilHowl -= 5;
        if (tier >= 3 && untilHowl <= 0) {
            untilHowl = HOWL_INTERVAL_TICKS;
            howl(boss, tier);
        } else if (untilCharge <= 0) {
            ferociousCharge(boss, tier);
        }
    }

    private void ferociousCharge(SlayerBossMob boss, int tier) {
        SkyBlockPlayer target = owner(boss);
        if (target == null) {
            return;
        }
        busy = true;
        boss.setFrozen(true);
        boss.lookAt(target);
        delayed(boss, CHARGE_WINDUP_TICKS, () -> attacks.leap(boss, target, player -> {
            hit(boss, player, boss.getBaseStatistics().getOverall(ItemStatistic.DAMAGE));
            trueHit(boss, player, TRUE_DAMAGE[tier - 1] * 2);
            Vec push = player.getPosition().sub(boss.getPosition()).asVec().withY(0);
            player.setVelocity((push.isZero() ? Vec.ZERO : push.normalize().mul(12)).withY(8));
            addFrenzy(boss, 1);
        }));
        delayed(boss, CHARGE_WINDUP_TICKS + LEAP_TICKS + 1, () -> {
            boss.setFrozen(false);
            busy = false;
            untilCharge = frenzy.chargeIntervalTicks();
        });
    }

    private void howl(SlayerBossMob boss, int tier) {
        busy = true;
        howling = true;
        boss.setFrozen(true);
        WolfAttacks.howl(boss.getInstance(), boss.getPosition());
        for (int tick = 5; tick <= HOWL_TICKS; tick += 5) {
            delayed(boss, tick, () -> {
                if (!howling) {
                    return;
                }
                double radius = frenzy.howlRadius();
                WolfAttacks.ring(boss.getInstance(), boss.getPosition(), radius, Particle.SONIC_BOOM);
                nearbyPlayers(boss, radius).forEach(player -> trueHit(boss, player, TRUE_DAMAGE[tier - 1] * 3));
            });
        }
        delayed(boss, HOWL_TICKS + 1, () -> {
            howling = false;
            boss.setFrozen(false);
            busy = false;
        });
    }

    private void callPups(SlayerBossMob boss) {
        int tier = tier(boss);
        pups.clear();
        for (WolfBreed breed : WolfBreed.pack(tier)) {
            AlphaWolfMob pup = new AlphaWolfMob(boss, attacks, breed, tier, maxHealth(boss) * PUP_HEALTH_SHARE, dead -> {
                lastPupDeath = System.currentTimeMillis();
                addFrenzy(boss, 3);
            });
            pups.add(pup);
            pup.setInstance(boss.getInstance(), boss.getPosition().add(Math.random() * 3 - 1.5, 0, Math.random() * 3 - 1.5));
        }
        WolfAttacks.howl(boss.getInstance(), boss.getPosition());
    }

    private int livingPups() {
        return (int) pups.stream().filter(pup -> !pup.isDead() && !pup.isRemoved()).count();
    }
}
