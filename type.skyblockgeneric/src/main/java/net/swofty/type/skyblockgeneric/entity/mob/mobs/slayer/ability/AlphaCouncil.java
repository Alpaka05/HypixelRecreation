package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Sven Packmaster V. The boss hides in one of four Alpha Chiefs and is only vulnerable outside:
 * <ul>
 *   <li>1M damage to the possessed Chief drives it out for five seconds.</li>
 *   <li>Killing another Chief triggers <b>Spectrerush</b>: a heavy hit on the owner and five stacks of
 *       Bloodfrenzy, after which the boss is out as well, but takes only a fifth of the damage.</li>
 *   <li><b>Dematerialization</b> from 66 %: it no longer shows which Chief it goes for.</li>
 *   <li><b>Polterage</b> from 33 %: no more possession; it pulls its target in, floats up and uses the
 *       possessed attacks itself while two of the Chiefs join in.</li>
 * </ul>
 */
final class AlphaCouncil {
    static final double EJECT_DAMAGE = 1_000_000;

    private static final double SPECTRERUSH_DAMAGE = 2_000;
    private static final int SPECTRERUSH_STACKS = 5;
    private static final double SPECTRERUSH_DAMAGE_TAKEN = 0.2;
    private static final int VULNERABLE_TICKS = 100;
    private static final int LEVITATE_TICKS = 60;
    /* Hypixel does not publish these. */
    private static final double CHIEF_HEALTH = 1_000_000;
    private static final int CHIEF_RETURN_TICKS = 300;

    private final SlayerBossMob boss;
    private final SvenPackmasterAbility ability;
    private final WolfAttacks attacks;
    private final List<AlphaWolfMob> chiefs = new CopyOnWriteArrayList<>();
    private @Nullable AlphaWolfMob possessed;
    private double damageToPossessed;
    private double damageTaken;
    private boolean polterage;
    private boolean ended;
    private int phase;

    AlphaCouncil(SlayerBossMob boss, SvenPackmasterAbility ability, WolfAttacks attacks) {
        this.boss = boss;
        this.ability = ability;
        this.attacks = attacks;
    }

    void start() {
        for (WolfBreed breed : WolfBreed.values()) {
            summon(breed);
        }
        possessNext();
    }

    synchronized void end() {
        ended = true;
        chiefs.forEach(AlphaWolfMob::despawnQuietly);
        chiefs.clear();
        possessed = null;
    }

    synchronized float modifyIncomingDamage(float amount) {
        float reduced = (float) (amount * damageTaken);
        double floor = LeapingSlayerAbility.maxHealth(boss) / 3;
        if (!polterage && reduced > 0 && boss.getHealth() - reduced <= floor) {
            polterage = true;
            ability.delayed(boss, 1, this::startPolterage);
            return LeapingSlayerAbility.stopAt(boss, reduced, floor);
        }
        return reduced;
    }

    /** Maul comes from the Chief the boss sits in. */
    synchronized Pos maulCentre() {
        return possessed == null ? boss.getPosition() : possessed.getPosition();
    }

    synchronized @Nullable AlphaWolfMob possessed() {
        return possessed;
    }

    synchronized boolean isPolterage() {
        return polterage;
    }

    List<AlphaWolfMob> chiefs() {
        return chiefs;
    }

    private void summon(WolfBreed breed) {
        AlphaWolfMob chief = new AlphaWolfMob(boss, attacks, breed, 5, CHIEF_HEALTH, this::onChiefDeath);
        chiefs.add(chief);
        chief.setInstance(boss.getInstance(),
            boss.getPosition().add(ThreadLocalRandom.current().nextDouble(-3, 3), 0, ThreadLocalRandom.current().nextDouble(-3, 3)));
    }

    synchronized void possessNext() {
        List<AlphaWolfMob> alive = chiefs.stream().filter(chief -> !chief.isDead() && !chief.isRemoved()).toList();
        if (ended || polterage || alive.isEmpty()) {
            return;
        }
        phase++;
        AlphaWolfMob next = alive.get(ThreadLocalRandom.current().nextInt(alive.size()));
        next.setResting(false);
        possessed = next;
        damageToPossessed = 0;
        damageTaken = 0;
        boss.setFrozen(true);
        boolean hidden = boss.getHealth() <= LeapingSlayerAbility.maxHealth(boss) * 2 / 3;
        if (hidden) {
            boss.setInvisible(true);
        } else {
            LeapingSlayerAbility.leap(boss, next.getPosition());
            ability.delayed(boss, LeapingSlayerAbility.LEAP_TICKS, () -> vanishInto(next));
        }
        next.possess(this::onPossessedDamage);
    }

    private synchronized void vanishInto(AlphaWolfMob chief) {
        if (possessed == chief) {
            boss.setInvisible(true);
            WolfAttacks.particle(boss.getInstance(), chief.getPosition().add(0, 0.5, 0), Particle.WITCH, 30);
        }
    }

    private synchronized void onPossessedDamage(float amount) {
        damageToPossessed += amount;
        AlphaWolfMob chief = possessed;
        if (chief != null && damageToPossessed >= EJECT_DAMAGE) {
            chief.setResting(true);
            comeOut(1);
        }
    }

    private synchronized void onChiefDeath(AlphaWolfMob chief) {
        chiefs.remove(chief);
        if (ended || boss.isRemoved()) {
            return;
        }
        ability.delayed(boss, CHIEF_RETURN_TICKS, () -> summon(chief.breed()));
        if (polterage) {
            return;
        }
        comeOut(SPECTRERUSH_DAMAGE_TAKEN);
        SkyBlockPlayer target = ability.owner(boss);
        if (target != null) {
            LeapingSlayerAbility.leap(boss, target.getPosition());
            ability.trueHit(boss, target, SPECTRERUSH_DAMAGE * ability.frenzy().spectrerushMultiplier());
        }
        ability.addFrenzy(boss, SPECTRERUSH_STACKS);
    }

    /** Puts the boss next to its Chief, vulnerable, and sends it into another one when the time is up. */
    private void comeOut(double takes) {
        AlphaWolfMob chief = possessed;
        possessed = null;
        damageTaken = takes;
        boss.setInvisible(false);
        boss.setFrozen(false);
        if (chief != null) {
            chief.release();
            boss.teleport(chief.getPosition());
        }
        int current = ++phase;
        ability.delayed(boss, VULNERABLE_TICKS, () -> endVulnerability(current));
    }

    private synchronized void endVulnerability(int startedIn) {
        if (phase == startedIn) {
            chiefs.forEach(chief -> chief.setResting(false));
            possessNext();
        }
    }

    private synchronized void startPolterage() {
        phase++;
        if (possessed != null) {
            possessed.release();
            possessed = null;
        }
        damageTaken = 1;
        boss.setInvisible(false);
        boss.setFrozen(true);
        polterageRound();
        teleportAround();
    }

    /** Pull, float, strike, and again. */
    private void polterageRound() {
        if (ended) {
            return;
        }
        List<AlphaWolfMob> order = new ArrayList<>(chiefs);
        Collections.shuffle(order);
        for (int i = 0; i < order.size(); i++) {
            order.get(i).setResting(i >= 2);
        }

        SkyBlockPlayer target = ability.owner(boss);
        if (target != null) {
            target.setVelocity(LeapingSlayerAbility.leapVelocity(target.getPosition(), boss.getPosition()));
        }
        boss.setNoGravity(true);
        boss.setVelocity(new Vec(0, 1, 0));
        ability.delayed(boss, LEVITATE_TICKS, () -> {
            boss.setNoGravity(false);
            boss.setVelocity(Vec.ZERO);
            SkyBlockPlayer victim = ability.owner(boss);
            WolfBreed[] breeds = WolfBreed.values();
            int wait = victim == null ? 40
                : attacks.possessed(breeds[ThreadLocalRandom.current().nextInt(breeds.length)], boss, victim);
            ability.delayed(boss, wait, this::polterageRound);
        });
    }

    private void teleportAround() {
        ability.delayed(boss, ThreadLocalRandom.current().nextInt(50, 101), () -> {
            SkyBlockPlayer target = ability.owner(boss);
            if (target != null && !ended) {
                double angle = Math.random() * 2 * Math.PI;
                Pos spot = target.getPosition().add(Math.cos(angle) * 4, 0, Math.sin(angle) * 4);
                if (boss.getInstance().isChunkLoaded(spot) && !boss.getInstance().getBlock(spot).solid()) {
                    boss.teleport(spot);
                }
            }
            teleportAround();
        });
    }
}
