package net.swofty.type.crimsonisle.kuudra;

import lombok.RequiredArgsConstructor;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static net.swofty.type.crimsonisle.kuudra.KuudraMobType.*;

/** Spawns Kuudra's minions and drives everything they do besides walking and hitting. */
@RequiredArgsConstructor
class KuudraWaves {
    /** Seconds into the fight at which a minion starts to appear. The last three are not documented. */
    private static final Map<KuudraMobType, Integer> SPAWN_SECONDS = new EnumMap<>(Map.of(
            FOLLOWER, 30, INFERNO_MAGMA_CUBE, 50, BERSERKER, 70, LANDMINE, 90, KNOCKER, 110, WITHER_SENTRY, 110,
            BLIGHT, 130, SLASHER, 130, BLAZING_GOLEM, 150));
    private static final int WAVE_TICKS = 10 * 20;
    private static final int BASE_LIMIT = 6;
    private static final int LIMIT_PER_PLAYER = 3;
    private static final double SPAWN_RADIUS = 30;

    /** Kuudra sends Wandering Blazes, Dropships or Magma Followers every 90 seconds. */
    private static final int SPECIAL_TICKS = 90 * 20;
    private static final int SPECIAL_GROUP = 4;
    private static final double DROPSHIP_BLOCKS_PER_TICK = 0.12;
    private static final double DROPSHIP_HEIGHT = 14;
    private static final double MERGE_RADIUS = 4;
    private static final double FOLLOWER_BLOCKS_PER_TICK = 0.08;
    private static final int OMEGAGMA_FUSE_TICKS = 5 * 20;
    private static final double OMEGAGMA_RADIUS = 10;
    private static final double OMEGAGMA_MAX_HEALTH = 0.5;

    private static final int SHOT_TICKS = 3 * 20;
    private static final double SHOT_BLOCKS_PER_TICK = 0.7;
    private static final double SHOT_RANGE = 45;
    private static final int BLIGHT_PHASE_TICKS = 5 * 20;
    private static final int TNT_FUSE_TICKS = 40;
    private static final double EXPLOSION_RADIUS = 4;
    private static final int BALLISTA_ATTACK_TICKS = 40;
    private static final double BALLISTA_RADIUS = 6;

    private final KuudraRun run;
    private final List<KuudraMob> mobs = new ArrayList<>();
    private final List<Charge> charges = new ArrayList<>();
    private int startedAtTick;
    private int nextSpecialAtTick = Integer.MAX_VALUE;
    private int specials;
    private int wave;

    void start() {
        startedAtTick = run.getTick();
    }

    void startSpecials() {
        nextSpecialAtTick = run.getTick() + SPECIAL_TICKS;
    }

    /** The waves before the current one. */
    int defeatedWaves() {
        return Math.max(0, wave - 1);
    }

    List<KuudraMob> alive() {
        return List.copyOf(mobs);
    }

    KuudraMob spawn(KuudraMobType type, Pos position) {
        KuudraMob mob = new KuudraMob(run, type);
        mobs.add(mob);
        mob.setInstance(run.instance(), position);
        return mob;
    }

    void tick() {
        int elapsed = run.getTick() - startedAtTick;
        if (!run.isInLair()) {
            if (elapsed % WAVE_TICKS == 0) {
                wave++;
                spawnWave(elapsed / 20);
            }
            if (run.getTick() >= nextSpecialAtTick) {
                nextSpecialAtTick = run.getTick() + SPECIAL_TICKS;
                spawnSpecial();
            }
        }
        for (KuudraMob mob : alive()) {
            if (mob.isRemoved()) {
                mobs.remove(mob);
                continue;
            }
            mob.age();
            if (!mob.isFrozen()) act(mob);
        }
        charges.removeIf(charge -> {
            if (run.getTick() < charge.explodesAtTick) return false;
            explode(charge.source, charge.position);
            return true;
        });
    }

    private void spawnWave(int seconds) {
        List<KuudraMobType> unlocked = SPAWN_SECONDS.entrySet().stream()
                .filter(entry -> seconds >= entry.getValue()).map(Map.Entry::getKey).toList();
        if (unlocked.isEmpty()) return;
        int players = run.memberCount();
        for (int index = 0; index <= players && mobs.size() < BASE_LIMIT + LIMIT_PER_PLAYER * players; index++) {
            KuudraMobType type = unlocked.get(run.random().nextInt(unlocked.size()));
            spawn(type, type == WITHER_SENTRY ? KuudraArena.ISLANDS.get(run.random().nextInt(KuudraArena.ISLANDS.size())) : platformSpot());
        }
    }

    private Pos platformSpot() {
        double angle = run.random().nextDouble() * 2 * Math.PI;
        double distance = 14 + run.random().nextDouble() * (SPAWN_RADIUS - 14);
        return KuudraArena.CENTER.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance)
                .withY(KuudraArena.platformTop(distance) + 0.1);
    }

    private void spawnSpecial() {
        switch (specials++ % 3) {
            case 0 -> {
                run.elle("A group of <c>Wandering Blazes<f> are emerging from Kuudra's mouth!");
                for (int index = 0; index < SPECIAL_GROUP; index++) spawn(WANDERING_BLAZE, platformSpot());
            }
            case 1 -> {
                int amount = specials > 3 ? 2 : 1;
                run.elle(amount == 1 ? "A <c>Dropship<f> is approaching! Take it down before it's too late!"
                        : "A fleet of <c>Dropships<f> are approaching! Take them down before it's too late!");
                for (int index = 0; index < amount; index++) {
                    double angle = run.random().nextDouble() * 2 * Math.PI;
                    spawn(DROPSHIP, KuudraArena.CENTER.add(Math.cos(angle) * 70, DROPSHIP_HEIGHT, Math.sin(angle) * 70));
                }
            }
            default -> {
                run.elle("Look out, <c>Magma Followers<f>! Don't let them merge!");
                for (int index = 0; index < SPECIAL_GROUP; index++) spawn(MAGMA_FOLLOWER, platformSpot());
            }
        }
    }

    private void act(KuudraMob mob) {
        switch (mob.getType()) {
            case WITHER_SENTRY -> shoot(mob, EntityType.WITHER_SKULL, false);
            case MAGMA_BACTERIA -> shoot(mob, EntityType.SMALL_FIREBALL, true);
            case DROPSHIP -> flyIn(mob);
            case MAGMA_FOLLOWER -> merge(mob);
            case OMEGAGMA -> {
                if (mob.getAge() >= OMEGAGMA_FUSE_TICKS) selfDestruct(mob);
            }
            case BLIGHT -> {
                if (mob.getAge() % 10 == 0) {
                    run.instance().sendGroupedPacket(new ParticlePacket(isImmune(mob) ? Particle.FLAME : Particle.WAX_ON,
                            mob.getPosition().add(0, 1.5, 0), new Vec(0.4, 0.8, 0.4), 0, 8));
                }
            }
            default -> {
                if (mob.getAge() % BALLISTA_ATTACK_TICKS == 0
                        && KuudraArena.fromCenter(mob.getPosition()) <= BALLISTA_RADIUS) run.getSupplies().onBallistaAttacked();
            }
        }
    }

    /** The red phase of a Blight. */
    static boolean isImmune(KuudraMob mob) {
        return mob.getType() == BLIGHT && mob.getAge() / BLIGHT_PHASE_TICKS % 2 == 1;
    }

    private void shoot(KuudraMob mob, EntityType projectile, boolean insideStomach) {
        if (mob.getAge() % SHOT_TICKS != SHOT_TICKS - 1) return;
        Pos from = mob.getPosition().add(0, 1.5, 0);
        KuudraMember target = run.living().stream()
                .filter(member -> member.isInStomach() == insideStomach)
                .filter(member -> member.getPlayer().getPosition().distance(from) <= SHOT_RANGE)
                .min(Comparator.comparingDouble(member -> member.getPlayer().getPosition().distanceSquared(from)))
                .orElse(null);
        if (target == null) return;
        Vec direction = target.getPlayer().getPosition().add(0, 1, 0).sub(from).asVec();
        if (direction.isZero()) return;
        new KuudraProjectile(projectile, direction.normalize().mul(SHOT_BLOCKS_PER_TICK), (position, _) -> run.hitBy(mob, position))
                .setInstance(run.instance(), from);
    }

    private void flyIn(KuudraMob ship) {
        Pos goal = KuudraArena.CENTER.add(0, DROPSHIP_HEIGHT, 0);
        Vec way = goal.sub(ship.getPosition()).asVec();
        if (way.length() > 1) {
            ship.teleport(ship.getPosition().add(way.normalize().mul(DROPSHIP_BLOCKS_PER_TICK)));
            return;
        }
        remove(ship);
        run.playSound("entity.generic.explode", 0.5F);
        run.fighters().forEach(member -> run.hurtByMaxHealth(ship, member, 1));
    }

    private void merge(KuudraMob follower) {
        Vec way = KuudraArena.CENTER.sub(follower.getPosition()).withY(0).asVec();
        if (way.length() > MERGE_RADIUS / 2) {
            Pos next = follower.getPosition().add(way.normalize().mul(FOLLOWER_BLOCKS_PER_TICK));
            follower.teleport(next.withY(KuudraArena.platformTop(KuudraArena.fromCenter(next))));
            return;
        }
        List<KuudraMob> group = mobs.stream().filter(mob -> mob.getType() == MAGMA_FOLLOWER).toList();
        if (!group.stream().allMatch(mob -> KuudraArena.fromCenter(mob.getPosition()) <= MERGE_RADIUS)) return;
        group.forEach(this::remove);
        spawn(OMEGAGMA, KuudraArena.CENTER);
    }

    private void selfDestruct(KuudraMob omegagma) {
        remove(omegagma);
        run.playSound("entity.generic.explode", 0.5F);
        for (KuudraMember member : run.fighters()) {
            if (member.getPlayer().getPosition().distance(omegagma.getPosition()) <= OMEGAGMA_RADIUS) {
                run.hurtByMaxHealth(omegagma, member, OMEGAGMA_MAX_HEALTH);
            }
        }
    }

    private void explode(KuudraMob source, Pos position) {
        run.instance().sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, position, Vec.ZERO, 0, 1));
        run.playSound("entity.generic.explode", 1F);
        for (KuudraMember member : run.fighters()) {
            if (member.getPlayer().getPosition().distance(position) <= EXPLOSION_RADIUS) {
                run.hurt(source, member, source.getType().damage(run.getTier()));
            }
        }
    }

    void onDeath(KuudraMob mob, @Nullable KuudraMember killer) {
        mobs.remove(mob);
        switch (mob.getType()) {
            case BERSERKER -> spawn(EXPLOSIVE_IMP, mob.getPosition());
            case EXPLOSIVE_IMP -> explode(mob, mob.getPosition());
            case LANDMINE -> {
                KuudraProjectile tnt = new KuudraProjectile(EntityType.TNT, Vec.ZERO, (_, _) -> false);
                tnt.setInstance(run.instance(), mob.getPosition());
                tnt.scheduleRemove(Duration.ofMillis(TNT_FUSE_TICKS * 50L));
                charges.add(new Charge(mob, mob.getPosition(), run.getTick() + TNT_FUSE_TICKS));
            }
            default -> {
            }
        }
        if (killer != null && run.random().nextDouble() * 100 < killer.perk(KuudraPerk.FREEZING_TOUCH)) {
            mobs.stream().filter(other -> other.getPosition().distance(mob.getPosition()) <= 8).forEach(other -> other.freeze(4_000));
        }
    }

    /** Sweeping Edge: a share of a hit on one minion also strikes those around it. */
    void sweep(KuudraMember member, KuudraMob target, double damage) {
        double share = member.perk(KuudraPerk.SWEEPING_EDGE) / 100;
        if (share == 0) return;
        for (KuudraMob other : alive()) {
            if (other != target && other.getPosition().distance(target.getPosition()) <= 5) strike(member, other, damage * share);
        }
    }

    void detonateNuke(KuudraMember member) {
        run.playSound("entity.generic.explode", 0.5F);
        for (KuudraMob mob : alive()) {
            if (mob.getPosition().distance(member.getPlayer().getPosition()) <= 20) {
                strike(member, mob, mob.getType().health(run.getTier()) * 0.8);
            }
        }
    }

    private static void strike(KuudraMember member, KuudraMob mob, double damage) {
        mob.damageDirectly(new Damage(DamageType.EXPLOSION, null, member.getPlayer(), member.getPlayer().getPosition(), (float) damage));
    }

    void remove(KuudraMob mob) {
        mobs.remove(mob);
        mob.despawnQuietly();
    }

    void removeAll() {
        alive().forEach(this::remove);
        charges.clear();
    }

    private record Charge(KuudraMob source, Pos position, int explodesAtTick) {
    }
}
