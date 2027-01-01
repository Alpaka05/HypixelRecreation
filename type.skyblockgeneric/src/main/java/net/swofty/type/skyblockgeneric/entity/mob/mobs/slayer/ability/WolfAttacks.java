package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * The attacks of the Alpha wolves: the normal ones every breed has, and the possessed ones of tier V,
 * which the boss also uses itself during Polterage. Possessed hits feed Bloodfrenzy.
 */
final class WolfAttacks {
    static final int FIRST_POSSESSED_ATTACK_TICKS = 20;

    private static final double POSSESSED_LEAP_DAMAGE = 750;
    private static final double POSSESSED_SPIT_DAMAGE = 450;
    private static final double FANGS_DAMAGE_PER_SECOND = 1_500;
    private static final double POSSESSED_BLAST_DAMAGE = 1_000;
    private static final double BLAST_RADIUS = 5;
    private static final double SHOCKWAVE_RADIUS = 9;
    private static final double CONTACT_RANGE = 2;
    private static final byte FANGS_BITE = 4;

    private final SlayerBossMob boss;
    private final SvenPackmasterAbility ability;

    WolfAttacks(SlayerBossMob boss, SvenPackmasterAbility ability) {
        this.boss = boss;
        this.ability = ability;
    }

    void normal(WolfBreed breed, AlphaWolfMob wolf, SkyBlockPlayer target, double damage) {
        switch (breed) {
            case WARRIOR -> {
                if (wolf.getDistance(target) <= 2.8) {
                    wolf.swingMainHand();
                    ability.hit(wolf, target, damage);
                }
            }
            case RANGER -> WolfSpit.shoot(wolf, target.getPosition(), player -> ability.hit(wolf, player, damage));
            case HOWLING -> shockwave(wolf, damage);
            case EXPLOSIVE -> {
                wolf.busyFor(30);
                blast(wolf, 30, player -> ability.hit(wolf, player, damage));
            }
        }
    }

    /** Starts a possessed attack and returns the ticks until the next one may follow. */
    int possessed(WolfBreed breed, SkyBlockMob attacker, SkyBlockPlayer target) {
        return switch (breed) {
            case WARRIOR -> {
                int leapTicks = LeapingSlayerAbility.LEAP_TICKS + 2;
                hold(attacker, leapTicks * 3);
                for (int i = 0; i < 3; i++) {
                    after(attacker, 1 + i * leapTicks, () -> leapAt(attacker, target));
                }
                yield leapTicks * 3 + seconds(3, 5);
            }
            case RANGER -> {
                hold(attacker, 30);
                Vec away = attacker.getPosition().sub(target.getPosition()).asVec().withY(0);
                attacker.setVelocity((away.isZero() ? Vec.ZERO : away.normalize().mul(10)).withY(8));
                for (int i = 0; i < 5; i++) {
                    after(attacker, 10 + i * 3, () -> WolfSpit.shoot(attacker, target.getPosition(),
                        player -> possessedHit(attacker, player, POSSESSED_SPIT_DAMAGE)));
                }
                yield 25 + seconds(2, 4);
            }
            case HOWLING -> {
                fangs(attacker);
                yield 100;
            }
            case EXPLOSIVE -> {
                hold(attacker, 75);
                for (int i = 0; i < 3; i++) {
                    after(attacker, 1 + i * 25, () -> {
                        attacker.teleport(target.getPosition());
                        attacker.getInstance().playSound(Sound.sound(Key.key("entity.enderman.teleport"),
                            Sound.Source.HOSTILE, 1f, 1f), target.getPosition());
                        blast(attacker, 20, player -> possessedHit(attacker, player, POSSESSED_BLAST_DAMAGE));
                    });
                }
                yield 75 + seconds(3, 5);
            }
        };
    }

    /** Leaps at the target and calls {@code onContact} for every player touched on the way, once each. */
    void leap(SkyBlockMob attacker, SkyBlockPlayer target, Consumer<SkyBlockPlayer> onContact) {
        LeapingSlayerAbility.leap(attacker, target.getPosition());
        Set<SkyBlockPlayer> touched = new HashSet<>();
        for (int tick = 2; tick <= LeapingSlayerAbility.LEAP_TICKS; tick += 2) {
            after(attacker, tick, () -> playersNear(attacker.getInstance(), attacker.getPosition(), CONTACT_RANGE).stream()
                .filter(touched::add)
                .forEach(onContact));
        }
    }

    private void leapAt(SkyBlockMob attacker, SkyBlockPlayer target) {
        leap(attacker, target, player -> possessedHit(attacker, player, POSSESSED_LEAP_DAMAGE));
    }

    private void possessedHit(SkyBlockMob attacker, SkyBlockPlayer player, double damage) {
        ability.trueHit(attacker, player, damage);
        ability.addFrenzy(boss, 1);
    }

    /** A ring along the ground; jumping over it avoids it. */
    private void shockwave(AlphaWolfMob wolf, double damage) {
        Instance instance = wolf.getInstance();
        Pos centre = wolf.getPosition();
        wolf.busyFor(20);
        howl(instance, centre);
        Set<SkyBlockPlayer> touched = new HashSet<>();
        for (int radius = 1; radius <= SHOCKWAVE_RADIUS; radius++) {
            int ring = radius;
            after(wolf, 10 + radius * 2, () -> {
                ring(instance, centre, ring, Particle.CLOUD);
                playersNear(instance, centre, ring + 1).stream()
                    .filter(player -> Math.abs(flatDistance(player.getPosition(), centre) - ring) <= 0.8)
                    .filter(player -> player.isOnGround() && Math.abs(player.getPosition().y() - centre.y()) <= 1.5)
                    .filter(touched::add)
                    .forEach(player -> ability.hit(wolf, player, damage));
            });
        }
    }

    private void blast(SkyBlockMob attacker, int chargeTicks, Consumer<SkyBlockPlayer> onHit) {
        for (int tick = 0; tick < chargeTicks; tick += 5) {
            after(attacker, tick + 1, () -> ring(attacker.getInstance(), attacker.getPosition(), BLAST_RADIUS, Particle.SMOKE));
        }
        after(attacker, chargeTicks, () -> {
            Instance instance = attacker.getInstance();
            Pos centre = attacker.getPosition();
            particle(instance, centre.add(0, 1, 0), Particle.EXPLOSION_EMITTER, 1);
            instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.HOSTILE, 1f, 1f), centre);
            playersNear(instance, centre, BLAST_RADIUS).forEach(onHit);
        });
    }

    /** Marks a pattern of spots that turn into evoker fangs two seconds later. */
    private void fangs(SkyBlockMob attacker) {
        Instance instance = attacker.getInstance();
        List<Pos> pits = fangPattern(attacker.getPosition());
        for (int tick = 1; tick < 40; tick += 5) {
            after(attacker, tick, () -> pits.forEach(pit -> particle(instance, pit, Particle.WITCH, 2)));
        }
        after(attacker, 40, () -> {
            for (Pos pit : pits) {
                Entity fang = new Entity(EntityType.EVOKER_FANGS);
                fang.setNoGravity(true);
                fang.setInstance(instance, pit).thenRun(() -> fang.triggerStatus(FANGS_BITE));
                fang.scheduler().buildTask(fang::remove).delay(net.minestom.server.timer.TaskSchedule.tick(22)).schedule();
            }
        });
        after(attacker, 45, () -> instance.getPlayers().stream()
            .filter(SkyBlockPlayer.class::isInstance)
            .map(SkyBlockPlayer.class::cast)
            .filter(player -> pits.stream().anyMatch(pit -> pit.distance(player.getPosition()) <= 1.1))
            .toList()
            .forEach(player -> possessedHit(attacker, player, FANGS_DAMAGE_PER_SECOND)));
    }

    static List<Pos> fangPattern(Pos centre) {
        List<Pos> pits = new ArrayList<>();
        for (int radius = 2; radius <= 6; radius += 2) {
            int count = radius * 4;
            for (int i = 0; i < count; i++) {
                double angle = 2 * Math.PI * i / count;
                pits.add(centre.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius));
            }
        }
        return pits;
    }

    static void howl(Instance instance, Pos at) {
        instance.playSound(Sound.sound(Key.key("entity.wolf.howl"), Sound.Source.HOSTILE, 2f, 1f), at);
    }

    static void ring(Instance instance, Pos centre, double radius, Particle particle) {
        int points = (int) Math.max(8, radius * 6);
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            particle(instance, centre.add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius), particle, 1);
        }
    }

    static void particle(Instance instance, Pos at, Particle particle, int count) {
        ParticlePacket packet = new ParticlePacket(particle, true, true, at.x(), at.y(), at.z(), 0.1f, 0.1f, 0.1f, 0.02f, count);
        instance.getPlayers().stream()
            .filter(player -> player.getPosition().distanceSquared(at) <= 48 * 48)
            .forEach(player -> player.sendPacket(packet));
    }

    static List<SkyBlockPlayer> playersNear(Instance instance, Pos centre, double range) {
        return instance.getPlayers().stream()
            .filter(SkyBlockPlayer.class::isInstance)
            .map(SkyBlockPlayer.class::cast)
            .filter(player -> player.getPosition().distanceSquared(centre) <= range * range)
            .toList();
    }

    /** Runs on the boss' clock, and only while both the boss and the attacker are still there. */
    private void after(SkyBlockMob attacker, int ticks, Runnable action) {
        ability.delayed(boss, ticks, () -> {
            if (!attacker.isRemoved() && !attacker.isDead() && attacker.getInstance() != null) {
                action.run();
            }
        });
    }

    private void hold(SkyBlockMob attacker, int ticks) {
        if (attacker instanceof AlphaWolfMob wolf) {
            wolf.busyFor(ticks);
        }
    }

    private static double flatDistance(Pos first, Pos second) {
        return first.withY(0).distance(second.withY(0));
    }

    private static int seconds(int from, int to) {
        return ThreadLocalRandom.current().nextInt(from * 20, to * 20 + 1);
    }
}
