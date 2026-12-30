package net.swofty.type.skyblockgeneric.skilltree;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.network.packet.server.play.ParticlePacket;
import net.minestom.server.particle.Particle;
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
    private static final int RADIUS = 3;

    private Pickobulus() {
    }

    static boolean launch(SkyBlockPlayer player, SkyBlockItem tool) {
        Point target = player.getTargetBlockPosition(ThrownTool.RANGE);
        if (target == null) return false;
        ThrownTool.fly(player, player.getPosition().add(0, player.getEyeHeight(), 0), target,
                () -> explode(player, tool, target.asBlockVec()));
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
