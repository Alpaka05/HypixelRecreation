package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ThreadLocalRandom;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

/**
 * Sven Packmaster V. The boss hides in one of four Alpha Chiefs and is only vulnerable outside:
 * <ul>
 *   <li>1M damage to the possessed Chief stuns that Chief and drives the boss out for five seconds.</li>
 *   <li>Killing another Chief triggers <b>Spectrerush</b>: a heavy hit on the owner and five stacks of
 *       Bloodfrenzy, after which the boss is out as well, but takes only a fifth of the damage.</li>
 *   <li><b>Dematerialization</b> from 66 %: it no longer shows which Chief it goes for.</li>
 *   <li><b>Polterage</b> from 33 %: no more possession; it pulls its target in, floats up and uses the
 *       possessed attacks itself while two of the Chiefs join in.</li>
 * </ul>
 * Solvers (SkyHanni, CaribouStonks) tell the possessed Chief by the boss's name tag floating over it and by
 * pairs of soul particles on it.
 */
final class AlphaCouncil {
    static final double EJECT_DAMAGE = 1_000_000;

    private static final double SPECTRERUSH_DAMAGE = 2_000;
    private static final int SPECTRERUSH_STACKS = 5;
    private static final double SPECTRERUSH_DAMAGE_TAKEN = 0.2;
    private static final int VULNERABLE_TICKS = 100;
    private static final int LEVITATE_TICKS = 60;
    private static final double CHIEF_HEALTH = 8_000_000;
    private static final int SOULS = 2;
    /* Hypixel does not publish these. */
    private static final int CHIEF_RETURN_TICKS = 300;
    private static final int SOUL_INTERVAL_TICKS = 10;

    private final SlayerBossMob boss;
    private final SvenPackmasterAbility ability;
    private final WolfAttacks attacks;
    private final List<AlphaWolfMob> chiefs = new CopyOnWriteArrayList<>();
    private @Nullable AlphaWolfMob possessed;
    private double damageToPossessed;
    private double damageTaken;
    private boolean polterage;
    private boolean ended;
    private boolean waitingForChief;
    private long vulnerableUntil;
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
        ability.repeating(boss, SOUL_INTERVAL_TICKS, SOUL_INTERVAL_TICKS, this::showSouls);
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

    /** {@code Vulnerable (5s) Protected (80%) 5 }: how long the boss is out, what it resists and its Bloodfrenzy. */
    synchronized String timerPrefix() {
        StringBuilder prefix = new StringBuilder();
        long left = vulnerableUntil - System.currentTimeMillis();
        if (possessed == null && !polterage && left > 0) {
            prefix.append("Vulnerable (").append(Math.ceilDiv(left, 1000L)).append("s) ");
            if (damageTaken < 1) {
                prefix.append("Protected (").append(Math.round((1 - damageTaken) * 100)).append("%) ");
            }
        }
        int stacks = ability.frenzy().stacks();
        return stacks > 0 ? prefix.append(stacks).append(' ').toString() : prefix.toString();
    }

    private void summon(WolfBreed breed) {
        AlphaWolfMob chief = new AlphaWolfMob(boss, attacks, breed, 5, CHIEF_HEALTH, this::onChiefDeath);
        chiefs.add(chief);
        chief.setInstance(boss.getInstance(),
            boss.getPosition().add(ThreadLocalRandom.current().nextDouble(-3, 3), 0, ThreadLocalRandom.current().nextDouble(-3, 3)));
    }

    synchronized void possessNext() {
        List<AlphaWolfMob> alive = chiefs.stream().filter(chief -> !chief.isDead() && !chief.isRemoved()).toList();
        waitingForChief = alive.isEmpty();
        if (ended || polterage || waitingForChief) {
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
            hideIn(next);
        } else {
            LeapingSlayerAbility.leap(boss, next.getPosition());
            for (int tick = 2; tick < LeapingSlayerAbility.LEAP_TICKS; tick += 2) {
                ability.delayed(boss, tick, () -> souls(boss));
            }
            ability.delayed(boss, LeapingSlayerAbility.LEAP_TICKS, () -> vanishInto(next));
        }
        next.possess(this::onPossessedDamage);
    }

    private synchronized void vanishInto(AlphaWolfMob chief) {
        if (possessed == chief) {
            hideIn(chief);
            WolfAttacks.particle(boss.getInstance(), chief.getPosition().add(0, 0.5, 0), Particle.WITCH, 30);
        }
    }

    private void hideIn(AlphaWolfMob chief) {
        boss.setInvisible(true);
        boss.floatNameTagsOver(chief);
    }

    private void showYourself() {
        boss.setInvisible(false);
        boss.floatNameTagsOver(null);
    }

    private synchronized void showSouls() {
        if (possessed != null && boss.isInvisible()) {
            souls(possessed);
        }
    }

    private static void souls(SkyBlockMob at) {
        WolfAttacks.particle(at.getInstance(), at.getPosition().add(0, 0.5, 0), Particle.SOUL, SOULS);
    }

    private synchronized void onPossessedDamage(float amount) {
        damageToPossessed += amount;
        AlphaWolfMob chief = possessed;
        if (chief != null && damageToPossessed >= EJECT_DAMAGE) {
            chief.stun();
            comeOut(1);
        }
    }

    private synchronized void onChiefDeath(AlphaWolfMob chief) {
        chiefs.remove(chief);
        if (ended || boss.isRemoved()) {
            return;
        }
        ability.delayed(boss, CHIEF_RETURN_TICKS, () -> returnChief(chief.breed()));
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

    private synchronized void returnChief(WolfBreed breed) {
        summon(breed);
        if (waitingForChief) {
            possessNext();
        }
    }

    /** Puts the boss next to its Chief, vulnerable, and sends it into another one when the time is up. */
    private void comeOut(double takes) {
        AlphaWolfMob chief = possessed;
        possessed = null;
        damageTaken = takes;
        vulnerableUntil = System.currentTimeMillis() + VULNERABLE_TICKS * 50L;
        showYourself();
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
            chiefs.forEach(AlphaWolfMob::recover);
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
        showYourself();
        chiefs.forEach(AlphaWolfMob::recover);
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
