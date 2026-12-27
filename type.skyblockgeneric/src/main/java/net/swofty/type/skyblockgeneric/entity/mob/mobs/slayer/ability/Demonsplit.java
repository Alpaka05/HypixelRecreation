package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.EntityDamage;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.InfernoDemonMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.slayer.blaze.ArenaBlocks;
import net.swofty.type.skyblockgeneric.slayer.blaze.Attunement;
import net.swofty.type.skyblockgeneric.slayer.blaze.HellionShield;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;

/**
 * One Demonsplit: Quazii and Typhoeus fighting in the Inferno Demonlord's place.
 *
 * <p>Only one of them can be hurt at a time, Quazii first. On tier I the turn passes when he dies; from
 * tier II both carry Hellion Shields, and every attunement change hands the turn to the other demon.
 */
final class Demonsplit {
    private static final double[] HEALTH = {500_000, 1_750_000, 5_000_000, 10_000_000};
    private static final double[] DAMAGE = {2_500, 8_000, 12_000, 25_000};

    private static final double SCORCHED_ANGER_RANGE = 5;

    private static final double BEAM_DAMAGE = 1_500;
    private static final double BEAM_HEAL = 0.2;
    private static final double BEAM_LENGTH = 4;
    private static final double BEAM_HEIGHT = 1.2;
    private static final double BEAM_DEGREES_PER_TICK = 3;

    private static final double TRAIL_DAMAGE = 1_350;
    private static final int TRAIL_TICKS = 60;

    /** Beam and trail hurt a player at most once in this time. */
    private static final int CONTACT_COOLDOWN_TICKS = 20;

    private final int tier;
    private final ArenaBlocks arena;
    private final Supplier<List<SkyBlockPlayer>> fighters;
    private final InfernoDemonMob quazii;
    private final InfernoDemonMob typhoeus;
    private final Deque<TrailBlock> trail = new ArrayDeque<>();
    private final Map<UUID, Integer> beamContacts = new HashMap<>();
    private final Map<UUID, Integer> trailContacts = new HashMap<>();
    private double beamAngle;
    private int ticks;
    private Pos lastDeath;

    Demonsplit(SlayerBossMob boss, int tier, ArenaBlocks arena, Supplier<List<SkyBlockPlayer>> fighters) {
        this.tier = tier;
        this.arena = arena;
        this.fighters = fighters;
        this.lastDeath = boss.getPosition();
        this.quazii = spawn(boss, InfernoDemonMob.Demon.QUAZII, 1);
        this.typhoeus = spawn(boss, InfernoDemonMob.Demon.TYPHOEUS, -1);
        if (tier >= 2) {
            quazii.setShield(new HellionShield(Attunement.SPIRIT, Attunement.CRYSTAL));
            typhoeus.setShield(new HellionShield(Attunement.ASHEN, Attunement.AURIC));
            quazii.onShieldSwitch(demon -> passTurn(demon, typhoeus));
            typhoeus.onShieldSwitch(demon -> passTurn(demon, quazii));
        }
        typhoeus.setImmune(true);
        typhoeus.onAttack(this::scorchedAnger);
    }

    InfernoDemonMob quazii() {
        return quazii;
    }

    InfernoDemonMob typhoeus() {
        return typhoeus;
    }

    /** Where the last demon fell. */
    Pos lastDeath() {
        return lastDeath;
    }

    /** Moves the fight on by a tick; false once both demons are dead. */
    boolean tick() {
        ticks++;
        burnTrail();
        boolean quaziiFights = alive(quazii);
        boolean typhoeusFights = alive(typhoeus);
        if (quaziiFights) {
            lastDeath = quazii.getPosition();
            if (tier >= 3) {
                spinBeam();
            }
        }
        if (typhoeusFights) {
            lastDeath = typhoeus.getPosition();
            if (tier >= 4) {
                leaveTrail();
            }
        }
        // The survivor of the two has nobody left to take its turn.
        if (quaziiFights != typhoeusFights) {
            InfernoDemonMob survivor = quaziiFights ? quazii : typhoeus;
            if (survivor.isImmune()) {
                survivor.setImmune(false);
            }
        }
        return quaziiFights || typhoeusFights;
    }

    void end() {
        quazii.despawnQuietly();
        typhoeus.despawnQuietly();
        trail.forEach(block -> arena.restore(block.point()));
        trail.clear();
    }

    private InfernoDemonMob spawn(SlayerBossMob boss, InfernoDemonMob.Demon demon, int side) {
        InfernoDemonMob mob = InfernoDemonMob.create(boss.getOwnerUuid(), new InfernoDemonMob.Profile(
            demon, boss.getOwnerName(), boss.getLevel(), HEALTH[tier - 1], DAMAGE[tier - 1]));
        Pos beside = boss.getPosition().add(side, 0, 0);
        boolean free = arena.instance().isChunkLoaded(beside) && !arena.instance().getBlock(beside).solid();
        mob.setInstance(arena.instance(), free ? beside : boss.getPosition());
        return mob;
    }

    private static boolean alive(InfernoDemonMob demon) {
        return !demon.isDead() && !demon.isRemoved();
    }

    private static void passTurn(InfernoDemonMob from, InfernoDemonMob to) {
        if (alive(to)) {
            from.setImmune(true);
            to.setImmune(false);
        }
    }

    /** Typhoeus' attacks also hit everybody else around him, for half the damage. */
    private void scorchedAnger(Entity target) {
        for (SkyBlockPlayer player : fighters.get()) {
            if (player != target && player.getPosition().distance(typhoeus.getPosition()) <= SCORCHED_ANGER_RANGE) {
                double full = PlayerStatistics.runPrimaryDamageFormula(
                    typhoeus.getStatistics(), player.getStatistics().allStatistics()).getKey();
                player.damage(new EntityDamage(typhoeus, (float) (full / 2)));
            }
        }
    }

    /** ROFLcopter: a beam through Quazii that turns slowly, hurts whoever it touches and heals him for it. */
    private void spinBeam() {
        beamAngle = (beamAngle + BEAM_DEGREES_PER_TICK) % 360;
        Pos centre = quazii.getPosition().add(0, BEAM_HEIGHT, 0);
        if (ticks % 2 == 0) {
            drawBeam(centre);
        }
        for (SkyBlockPlayer player : fighters.get()) {
            if (beamTouches(centre, beamAngle, player.getPosition()) && contact(beamContacts, player)) {
                SlayerAbilitySupport.trueDamage(quazii, player, BEAM_DAMAGE);
                quazii.heal(HEALTH[tier - 1] * BEAM_HEAL);
            }
        }
    }

    /** Whether a beam reaching {@link #BEAM_LENGTH} blocks both ways from {@code centre} meets a player standing at {@code feet}. */
    static boolean beamTouches(Pos centre, double degrees, Pos feet) {
        if (centre.y() < feet.y() || centre.y() > feet.y() + 1.8) {
            return false;
        }
        double radians = Math.toRadians(degrees);
        double dx = feet.x() - centre.x();
        double dz = feet.z() - centre.z();
        double along = dx * Math.cos(radians) + dz * Math.sin(radians);
        double beside = dz * Math.cos(radians) - dx * Math.sin(radians);
        double halfWidth = 0.3;
        return Math.abs(along) <= BEAM_LENGTH + halfWidth && Math.abs(beside) <= halfWidth;
    }

    private void drawBeam(Pos centre) {
        Vec direction = new Vec(Math.cos(Math.toRadians(beamAngle)), 0, Math.sin(Math.toRadians(beamAngle)));
        for (double at = -BEAM_LENGTH; at <= BEAM_LENGTH; at += 0.5) {
            Pos point = centre.add(direction.mul(at));
            arena.instance().sendGroupedPacket(new ParticlePacket(Particle.FLAME, true, false,
                point.x(), point.y(), point.z(), 0f, 0f, 0f, 0f, 1));
        }
    }

    /** Trail of Fire: the ground Typhoeus walked over burns for a while. */
    private void leaveTrail() {
        Pos feet = typhoeus.getPosition();
        Point floor = new Vec(feet.blockX(), feet.blockY() - 1, feet.blockZ());
        Point fire = floor.add(0, 1, 0);
        if (arena.isFloor(floor, 1) && arena.place(fire, Block.FIRE)) {
            trail.addLast(new TrailBlock(fire, ticks + TRAIL_TICKS));
        }
    }

    private void burnTrail() {
        while (!trail.isEmpty() && trail.getFirst().until() <= ticks) {
            arena.restore(trail.removeFirst().point());
        }
        if (trail.isEmpty()) {
            return;
        }
        for (SkyBlockPlayer player : fighters.get()) {
            boolean touches = trail.stream().anyMatch(block -> player.getPosition().sameBlock(block.point()));
            if (touches && contact(trailContacts, player)) {
                SlayerAbilitySupport.trueDamage(typhoeus, player, TRAIL_DAMAGE);
            }
        }
    }

    private boolean contact(Map<UUID, Integer> contacts, SkyBlockPlayer player) {
        Integer last = contacts.get(player.getUuid());
        if (last != null && ticks - last < CONTACT_COOLDOWN_TICKS) {
            return false;
        }
        contacts.put(player.getUuid(), ticks);
        return true;
    }

    private record TrailBlock(Point point, int until) {
    }
}
