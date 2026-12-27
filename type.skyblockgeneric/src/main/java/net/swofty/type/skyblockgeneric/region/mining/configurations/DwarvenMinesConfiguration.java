package net.swofty.type.skyblockgeneric.region.mining.configurations;

import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegenConfiguration;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.skilltree.HotmPerks;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class DwarvenMinesConfiguration extends SkyBlockRegenConfiguration {
    private static final List<Material> MITHRIL = List.of(Material.CYAN_TERRACOTTA, Material.GRAY_WOOL,
            Material.LIGHT_BLUE_WOOL, Material.PRISMARINE, Material.DARK_PRISMARINE, Material.PRISMARINE_BRICKS);
    private static final List<Material> MITHRIL_AND_TITANIUM = List.of(Material.CYAN_TERRACOTTA, Material.GRAY_WOOL,
            Material.LIGHT_BLUE_WOOL, Material.PRISMARINE, Material.DARK_PRISMARINE, Material.PRISMARINE_BRICKS,
            Material.POLISHED_DIORITE);

    // Shared by every Dwarven Mines region, since each region type owns its own configuration instance.
    private static final Map<BlockVec, Block> MITHRIL_BENEATH_TITANIUM = new ConcurrentHashMap<>();

    @Override
    public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
        task.setIntermediaryBlock(Block.BEDROCK);

        BlockVec position = brokenBlock.asBlockVec();
        Block mined = task.getInitialMinedBlock();
        if (MineableBlock.get(mined) == MineableBlock.TITANIUM) {
            Block mithril = mithrilBeneath(task.getInstance(), position);
            MITHRIL_BENEATH_TITANIUM.remove(position);
            task.setReviveBlock(mithril == null ? mined : mithril);
            return task;
        }

        double titaniumChance = HotmPerks.titaniumChance(task.getPlayerWhoInitiated());
        if (ThreadLocalRandom.current().nextDouble(100) < titaniumChance) {
            MITHRIL_BENEATH_TITANIUM.put(position, mined);
            task.setReviveBlock(Block.POLISHED_DIORITE);
        } else {
            task.setReviveBlock(mined);
        }
        return task;
    }

    @Override
    public MiningTask handleStageTwo(MiningTask task, Pos brokenBlock) {
        return task;
    }

    @Override
    public List<Material> getMineableBlocks(Instance instance, Point point) {
        return mithrilBeneath(instance, point.asBlockVec()) == null ? MITHRIL : MITHRIL_AND_TITANIUM;
    }

    /**
     * Polished diorite is also a building block of the map. It only counts as titanium when it replaced mithril, or when
     * it sits in a mithril vein because the map was saved with titanium in it.
     */
    private static @Nullable Block mithrilBeneath(Instance instance, BlockVec position) {
        Block replaced = MITHRIL_BENEATH_TITANIUM.get(position);
        if (replaced != null) return replaced;

        for (BlockFace face : BlockFace.values()) {
            BlockVec neighbour = position.relative(face);
            if (!instance.isChunkLoaded(neighbour)) continue;
            Block block = instance.getBlock(neighbour);
            MineableBlock mineable = MineableBlock.get(block);
            if (mineable != null && mineable.isMithril()) return block;
        }
        return null;
    }

    @Override
    public long getRegenerationTime() {
        return 3000;
    }
}
