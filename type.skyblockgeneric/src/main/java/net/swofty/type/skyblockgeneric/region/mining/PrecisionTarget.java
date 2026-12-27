package net.swofty.type.skyblockgeneric.region.mining;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

/**
 * The particle that Precision Mining shows on the block; looking at it speeds up mining.
 */
final class PrecisionTarget {
    static final double SPEED_MULTIPLIER = 1.3;
    private static final double AIM_TOLERANCE = 0.2;
    private static final double SPAWN_RANGE = 0.35;

    private final Vec position;

    PrecisionTarget(SkyBlockPlayer player, Pos block) {
        Vec center = block.asVec().add(0.5);
        Vec toEye = eye(player).sub(center);
        BlockFace face = facing(toEye);
        Vec normal = face.toDirection().vec().asVec();
        Vec offset = new Vec(randomOffset(), randomOffset(), randomOffset());
        this.position = center.add(normal.mul(0.55)).add(offset.sub(normal.mul(offset.dot(normal))));
    }

    boolean update(SkyBlockPlayer player) {
        boolean aimed = isAimedAt(eye(player), player.getPosition().direction(), position);
        player.sendPacket(new ParticlePacket(aimed ? Particle.HAPPY_VILLAGER : Particle.CRIT, position, Vec.ZERO, 0, 1));
        return aimed;
    }

    static boolean isAimedAt(Vec eye, Vec direction, Vec target) {
        Vec toTarget = target.sub(eye);
        double along = toTarget.dot(direction);
        return along > 0 && toTarget.sub(direction.mul(along)).length() <= AIM_TOLERANCE;
    }

    static BlockFace facing(Vec toEye) {
        double x = Math.abs(toEye.x());
        double y = Math.abs(toEye.y());
        double z = Math.abs(toEye.z());
        if (y >= x && y >= z) return toEye.y() > 0 ? BlockFace.TOP : BlockFace.BOTTOM;
        if (x >= z) return toEye.x() > 0 ? BlockFace.EAST : BlockFace.WEST;
        return toEye.z() > 0 ? BlockFace.SOUTH : BlockFace.NORTH;
    }

    private static Vec eye(SkyBlockPlayer player) {
        return player.getPosition().asVec().add(0, player.getEyeHeight(), 0);
    }

    private static double randomOffset() {
        return ThreadLocalRandom.current().nextDouble(-SPAWN_RANGE, SPAWN_RANGE);
    }
}
