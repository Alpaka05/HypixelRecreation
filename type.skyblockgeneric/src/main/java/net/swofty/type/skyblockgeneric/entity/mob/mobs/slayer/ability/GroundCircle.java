package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.play.BlockChangePacket;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.DoubleFunction;

/** A disc of blocks drawn on the floor for the clients only; the instance itself is never changed. */
final class GroundCircle {
    private static final double VIEW_RANGE = 64D;
    private static final int SEARCH_DOWN = 4;

    private final Instance instance;
    private final Point center;
    private final Set<BlockVec> shown = ConcurrentHashMap.newKeySet();

    GroundCircle(Instance instance, Point center) {
        this.instance = instance;
        this.center = center;
    }

    void show(double radius, DoubleFunction<Block> blockAtDistance) {
        int reach = (int) Math.ceil(radius);
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double distance = Math.hypot(x, z);
                if (distance > radius) {
                    continue;
                }
                BlockVec floor = floorBelow(center.blockX() + x, center.blockY() + 1, center.blockZ() + z);
                if (floor != null) {
                    shown.add(floor);
                    send(floor, blockAtDistance.apply(distance));
                }
            }
        }
    }

    void clear() {
        for (BlockVec position : shown) {
            if (instance.isChunkLoaded(position)) {
                send(position, instance.getBlock(position));
            }
        }
        shown.clear();
    }

    Set<BlockVec> shown() {
        return Set.copyOf(shown);
    }

    private BlockVec floorBelow(int x, int y, int z) {
        BlockVec position = new BlockVec(x, y, z);
        if (!instance.isChunkLoaded(position) || instance.getBlock(position).solid()) {
            return null;
        }
        for (int down = 1; down <= SEARCH_DOWN; down++) {
            BlockVec below = new BlockVec(x, y - down, z);
            if (instance.getBlock(below).solid()) {
                return below;
            }
        }
        return null;
    }

    private void send(BlockVec position, Block block) {
        BlockChangePacket packet = new BlockChangePacket(position, block);
        for (Player player : instance.getPlayers()) {
            if (player.getPosition().distanceSquared(center) <= VIEW_RANGE * VIEW_RANGE) {
                player.sendPacket(packet);
            }
        }
    }
}
