package net.swofty.type.skyblockgeneric.region.mining.configurations.crimsonisle;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;

import java.util.List;

/** Blocks turn to bedrock and grow back as what they were; nether wart leaves its soul sand empty. */
public class CrimsonIsleConfiguration extends SkyBlockRegenConfiguration {

    @Override
    public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
        Block mined = task.getInitialMinedBlock();
        task.setIntermediaryBlock(mined.key().equals(Block.NETHER_WART.key()) ? Block.AIR : Block.BEDROCK);
        task.setReviveBlock(mined);
        return task;
    }

    @Override
    public MiningTask handleStageTwo(MiningTask task, Pos brokenBlock) {
        return MiningTask.never();
    }

    @Override
    public List<Material> getMineableBlocks(Instance instance, Point point) {
        return List.of(Material.NETHERRACK, Material.GLOWSTONE, Material.NETHER_QUARTZ_ORE, Material.NETHER_WART);
    }

    @Override
    public long getRegenerationTime() {
        return 3000;
    }
}
