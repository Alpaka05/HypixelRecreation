package net.swofty.type.skyblockgeneric.region.mining.configurations.crimsonisle;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;

import java.util.List;
import java.util.stream.Stream;

public class SmolderingTombConfiguration extends CrimsonIsleConfiguration {
    private static final List<Material> GEMSTONES = List.of(
            Material.WHITE_STAINED_GLASS, Material.WHITE_STAINED_GLASS_PANE);

    @Override
    public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
        MineableBlock mined = MineableBlock.get(task.getInitialMinedBlock());
        return mined != null && mined.isGemstone() ? regrowGemstone(task) : super.handleStageOne(task, brokenBlock);
    }

    @Override
    public List<Material> getMineableBlocks(Instance instance, Point point) {
        return Stream.concat(super.getMineableBlocks(instance, point).stream(), GEMSTONES.stream()).toList();
    }
}
