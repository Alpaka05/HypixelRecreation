package net.swofty.type.skyblockgeneric.skilltree;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.metadata.display.ItemDisplayMeta;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
import net.minestom.server.timer.TaskSchedule;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.region.mining.RegionMining;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * The thrown pickaxe that mines every exposed ore around the block it hits.
 */
final class Pickobulus {
    private static final int RANGE = 20;
    private static final double BLOCKS_PER_TICK = 1.5;
    private static final int RADIUS = 3;

    private Pickobulus() {
    }

    static boolean launch(SkyBlockPlayer player, SkyBlockItem tool) {
        Point target = player.getTargetBlockPosition(RANGE);
        if (target == null) return false;

        Instance instance = player.getInstance();
        Pos start = player.getPosition().add(0, player.getEyeHeight(), 0);
        int flightTicks = Math.max(1, (int) Math.ceil(start.distance(target.add(0.5, 0.5, 0.5)) / BLOCKS_PER_TICK));

        Entity thrown = new Entity(EntityType.ITEM_DISPLAY);
        thrown.setNoGravity(true);
        ItemDisplayMeta meta = (ItemDisplayMeta) thrown.getEntityMeta();
        meta.setItemStack(player.getItemInMainHand());
        meta.setPosRotInterpolationDuration(flightTicks);
        thrown.setInstance(instance, start);
        thrown.scheduler().scheduleNextTick(() -> thrown.teleport(start.withCoord(target.add(0.5, 0.5, 0.5))));

        player.scheduler().buildTask(() -> {
            thrown.remove();
            if (player.getInstance() == instance) explode(player, tool, target.asBlockVec());
        }).delay(TaskSchedule.tick(flightTicks + 1)).schedule();
        return true;
    }

    private static void explode(SkyBlockPlayer player, SkyBlockItem tool, BlockVec center) {
        Instance instance = player.getInstance();
        instance.sendGroupedPacket(new ParticlePacket(Particle.EXPLOSION_EMITTER, center.add(0.5, 0.5, 0.5),
                Pos.ZERO, 0, 1));
        instance.playSound(Sound.sound(Key.key("entity.generic.explode"), Sound.Source.PLAYER, 1f, 1f),
                center.x(), center.y(), center.z());

        ItemStatistics statistics = player.getStatistics().allStatistics();
        for (BlockVec block : exposedBlocks(center, position -> instance.isChunkLoaded(position)
                && instance.getBlock(position).air())) {
            if (RegionMining.canBreak(player, tool, block)) RegionMining.harvest(player, tool, statistics, block);
        }
    }

    /**
     * Collected before anything breaks, so blocks uncovered by the explosion itself stay untouched.
     */
    static List<BlockVec> exposedBlocks(BlockVec center, Predicate<BlockVec> air) {
        List<BlockVec> blocks = new ArrayList<>();
        for (int x = -RADIUS; x < RADIUS; x++) {
            for (int y = -RADIUS; y < RADIUS; y++) {
                for (int z = -RADIUS; z < RADIUS; z++) {
                    BlockVec position = center.add(x, y, z);
                    if (air.test(position)) continue;
                    for (BlockFace face : BlockFace.values()) {
                        if (!air.test(position.relative(face))) continue;
                        blocks.add(position);
                        break;
                    }
                }
            }
        }
        return blocks;
    }
}
