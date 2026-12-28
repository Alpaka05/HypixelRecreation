package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.metadata.monster.GuardianMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.commons.text.Text;

/**
 * Broken Heart Radiation: the Voidgloom Seraph sits down for 8 seconds. For the last 6 it is immune and
 * turns four walls of beams clockwise around itself, starting at the cardinal directions.
 *
 * <p>The beams are guardian lasers, which fade from blue to green on their own while they charge.
 * SkyHanni and Skyblocker time the phase from the moment the boss starts riding an armour stand.
 */
public final class BrokenHeartRadiation {
    static final int WINDUP_TICKS = 40;
    static final int BEAM_TICKS = 120;
    static final double BEAM_LENGTH = 20D;
    private static final double SWEEP_DEGREES = 260D;
    private static final double BEAM_REACH = 0.5D;
    private static final double[] BEAM_HEIGHTS = {0.5D, 1.5D, 2.5D};
    private static final double PLAYER_HEIGHT = 1.8D;
    private static final int GROUPS = 4;
    private static final int HIT_INTERVAL_TICKS = 10;

    private final Instance instance;
    private final Pos centre;
    private final LivingEntity seat = new LivingEntity(EntityType.ARMOR_STAND);
    private final List<Entity> guardians = new ArrayList<>();
    private final List<Entity> beamEnds = new ArrayList<>();
    private final Map<UUID, Integer> nextHit = new HashMap<>();
    private int ticks;

    public BrokenHeartRadiation(Entity boss) {
        this.instance = boss.getInstance();
        this.centre = boss.getPosition();
        seat.setInvisible(true);
        seat.setNoGravity(true);
        seat.setInstance(instance, centre).thenRun(() -> {
            seat.addPassenger(boss);
            seat.teleport(centre.sub(0, boss.getPosition().y() - centre.y(), 0));
        });
        instance.sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION, true, false,
            centre.add(0, 1.5, 0), new Vec(1, 1, 1), 0f, 12));
    }

    public boolean isFiring() {
        return ticks >= WINDUP_TICKS;
    }

    /**
     * Moves the phase on by one tick; true once it is over.
     *
     * @param onBeam       called for a fighter touched by a beam
     * @param onOutOfReach called twice a second for a fighter beyond the beams
     */
    public <T extends Entity> boolean tick(Collection<T> fighters, Consumer<T> onBeam, Consumer<T> onOutOfReach) {
        ticks++;
        int beamTick = ticks - WINDUP_TICKS;
        if (beamTick < 0) {
            return false;
        }
        if (beamTick == 0) {
            spawnBeams();
            return false;
        }
        if (beamTick > BEAM_TICKS) {
            return true;
        }

        double from = angle(beamTick - 1);
        double to = angle(beamTick);
        turnBeams(to);
        for (T fighter : fighters) {
            Vec offset = fighter.getPosition().sub(centre).asVec();
            if (Math.hypot(offset.x(), offset.z()) > BEAM_LENGTH) {
                if (beamTick % HIT_INTERVAL_TICKS == 0) {
                    onOutOfReach.accept(fighter);
                }
            } else if (touchesBeam(offset, from, to) && nextHit.getOrDefault(fighter.getUuid(), 0) <= beamTick) {
                nextHit.put(fighter.getUuid(), beamTick + HIT_INTERVAL_TICKS);
                onBeam.accept(fighter);
            }
        }
        return false;
    }

    public void remove() {
        for (Entity passenger : List.copyOf(seat.getPassengers())) {
            seat.removePassenger(passenger);
            passenger.teleport(centre);
        }
        seat.remove();
        guardians.forEach(Entity::remove);
        beamEnds.forEach(Entity::remove);
    }

    static double angle(int beamTick) {
        return SWEEP_DEGREES * beamTick / BEAM_TICKS;
    }

    /** Whether beams turning from one angle to another pass through a player at {@code offset} from the boss. */
    static boolean touchesBeam(Vec offset, double fromDegrees, double toDegrees) {
        double distance = Math.hypot(offset.x(), offset.z());
        if (distance > BEAM_LENGTH || !atBeamHeight(offset.y())) {
            return false;
        }
        if (distance <= BEAM_REACH) {
            return true;
        }
        double spacing = 360D / GROUPS;
        double bearing = Math.toDegrees(Math.atan2(-offset.x(), offset.z()));
        double behindBeam = ((bearing - fromDegrees) % spacing + spacing) % spacing;
        double tolerance = Math.toDegrees(Math.asin(BEAM_REACH / distance));
        return behindBeam <= toDegrees - fromDegrees + tolerance || behindBeam >= spacing - tolerance;
    }

    private static boolean atBeamHeight(double feet) {
        for (double height : BEAM_HEIGHTS) {
            if (height >= feet && height <= feet + PLAYER_HEIGHT) {
                return true;
            }
        }
        return false;
    }

    private void spawnBeams() {
        for (int group = 0; group < GROUPS; group++) {
            for (double height : BEAM_HEIGHTS) {
                NameTagStand end = new NameTagStand(Text.empty());
                end.setInstance(instance, beamEnd(group, height, 0));
                beamEnds.add(end);

                LivingEntity guardian = new LivingEntity(EntityType.GUARDIAN);
                guardian.setInvisible(true);
                guardian.setNoGravity(true);
                guardian.setSilent(true);
                guardian.editEntityMeta(GuardianMeta.class, meta -> meta.setTarget(end));
                guardian.setInstance(instance, centre.add(0, height - guardian.getEyeHeight(), 0));
                guardians.add(guardian);
            }
        }
    }

    private void turnBeams(double degrees) {
        int index = 0;
        for (int group = 0; group < GROUPS; group++) {
            for (double height : BEAM_HEIGHTS) {
                beamEnds.get(index++).teleport(beamEnd(group, height, degrees));
            }
        }
    }

    private Pos beamEnd(int group, double height, double degrees) {
        double radians = Math.toRadians(group * 360D / GROUPS + degrees);
        Point end = centre.add(-Math.sin(radians) * BEAM_LENGTH, height, Math.cos(radians) * BEAM_LENGTH);
        return end.asPos();
    }
}
