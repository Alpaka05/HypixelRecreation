package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Finds where a transmission ability puts the player. The line of sight decides how far it gets, so it
 * passes one-block holes but never a wall, and the destination always has room for the whole player.
 */
public final class TeleportPath {
    private static final double MAX_CARPET_HEIGHT = 0.0625;
    private static final int MAX_PASSABLE_SNOW_LAYERS = 3;

    private TeleportPath() {
    }

    public static Predicate<BlockVec> passableIn(Instance instance) {
        return position -> instance.isChunkLoaded(position) && isPassable(instance.getBlock(position));
    }

    /** The feet block to stand in after travelling along the line of sight, or null if nothing is reachable. */
    public static @Nullable BlockVec transmission(Predicate<BlockVec> passable, Pos feet, double eyeHeight, double distance) {
        BlockVec start = feet.asBlockVec();
        BlockVec[] destination = new BlockVec[1];
        walk(feet.add(0, eyeHeight, 0), feet.direction(), distance, block -> {
            if (!passable.test(block)) return false;
            BlockVec below = block.add(0, -1, 0);
            if (passable.test(below)) {
                destination[0] = below;
            } else if (passable.test(block.add(0, 1, 0))) {
                destination[0] = block;
            }
            return true;
        });
        return start.equals(destination[0]) ? null : destination[0];
    }

    /** The feet block on top of the targeted block, or null without a target or without room above it. */
    public static @Nullable BlockVec etherwarp(Predicate<BlockVec> passable, Pos feet, double eyeHeight, double distance) {
        BlockVec[] target = new BlockVec[1];
        walk(feet.add(0, eyeHeight, 0), feet.direction(), distance, block -> {
            if (passable.test(block)) return true;
            target[0] = block;
            return false;
        });
        if (target[0] == null) return null;
        BlockVec destination = target[0].add(0, 1, 0);
        return passable.test(destination) && passable.test(destination.add(0, 1, 0)) ? destination : null;
    }

    /** The point the player looks at: just in front of the first solid block, or the end of the range. */
    public static Pos crosshair(SkyBlockPlayer player, double distance) {
        Predicate<BlockVec> passable = passableIn(player.getInstance());
        Pos eyes = player.getPosition().add(0, player.getEyeHeight(), 0);
        Vec direction = eyes.direction();
        BlockVec[] blocked = new BlockVec[1];
        walk(eyes, direction, distance, block -> {
            if (passable.test(block)) return true;
            blocked[0] = block;
            return false;
        });
        if (blocked[0] == null) return eyes.add(direction.mul(distance));
        double toBlock = Math.min(distance, eyes.distance(blocked[0].add(0.5, 0.5, 0.5)));
        return eyes.add(direction.mul(Math.max(0, toBlock - 0.5)));
    }

    /** Visits every block the ray passes through, in order, until the visitor returns false. */
    static void walk(Point origin, Vec direction, double distance, Predicate<BlockVec> visitor) {
        int x = origin.blockX(), y = origin.blockY(), z = origin.blockZ();
        int stepX = (int) Math.signum(direction.x()), stepY = (int) Math.signum(direction.y()), stepZ = (int) Math.signum(direction.z());
        double deltaX = perBlock(direction.x()), deltaY = perBlock(direction.y()), deltaZ = perBlock(direction.z());
        double nextX = toBoundary(origin.x(), direction.x()), nextY = toBoundary(origin.y(), direction.y()), nextZ = toBoundary(origin.z(), direction.z());

        while (visitor.test(new BlockVec(x, y, z))) {
            double travelled = Math.min(nextX, Math.min(nextY, nextZ));
            if (travelled > distance) return;
            if (travelled == nextX) {
                x += stepX;
                nextX += deltaX;
            } else if (travelled == nextY) {
                y += stepY;
                nextY += deltaY;
            } else {
                z += stepZ;
                nextZ += deltaZ;
            }
        }
    }

    private static double perBlock(double direction) {
        return direction == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / direction);
    }

    private static double toBoundary(double origin, double direction) {
        if (direction == 0) return Double.POSITIVE_INFINITY;
        double fraction = origin - Math.floor(origin);
        return (direction > 0 ? 1 - fraction : fraction) * perBlock(direction);
    }

    static boolean isPassable(Block block) {
        if (block.air() || block.liquid()) return true;
        String name = block.key().value();
        if (name.equals("snow")) return Integer.parseInt(block.getProperty("layers")) <= MAX_PASSABLE_SNOW_LAYERS;
        if (name.equals("flower_pot") || name.startsWith("potted_")) return true;
        double height = block.registry().collisionShape().relativeEnd().y();
        return name.endsWith("carpet") ? height <= MAX_CARPET_HEIGHT : height <= 0;
    }
}
