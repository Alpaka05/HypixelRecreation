package net.swofty.type.skyblockgeneric.region.mining.configurations;

import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;

import java.util.List;
import java.util.stream.Stream;

public class GlaciteTunnelsConfiguration extends DwarvenMinesConfiguration {
    private static final List<Material> GEMSTONES = List.of(
            Material.RED_STAINED_GLASS, Material.RED_STAINED_GLASS_PANE,
            Material.ORANGE_STAINED_GLASS, Material.ORANGE_STAINED_GLASS_PANE,
            Material.LIGHT_BLUE_STAINED_GLASS, Material.LIGHT_BLUE_STAINED_GLASS_PANE,
            Material.LIME_STAINED_GLASS, Material.LIME_STAINED_GLASS_PANE,
            Material.PURPLE_STAINED_GLASS, Material.PURPLE_STAINED_GLASS_PANE,
            Material.YELLOW_STAINED_GLASS, Material.YELLOW_STAINED_GLASS_PANE,
            Material.BLACK_STAINED_GLASS, Material.BLACK_STAINED_GLASS_PANE,
            Material.BLUE_STAINED_GLASS, Material.BLUE_STAINED_GLASS_PANE,
            Material.BROWN_STAINED_GLASS, Material.BROWN_STAINED_GLASS_PANE,
            Material.GREEN_STAINED_GLASS, Material.GREEN_STAINED_GLASS_PANE);
    private static final List<Material> METALS = List.of(Material.PACKED_ICE, Material.TERRACOTTA,
            Material.BROWN_TERRACOTTA, Material.SMOOTH_RED_SANDSTONE, Material.INFESTED_COBBLESTONE, Material.CLAY);

    @Override
    public MiningTask handleStageOne(MiningTask task, Pos brokenBlock) {
        MineableBlock mined = MineableBlock.get(task.getInitialMinedBlock());
        if (mined != null && mined.isGemstone()) return regrowGemstone(task);
        if (!METALS.contains(MineableBlock.materialOf(task.getInitialMinedBlock()))) return super.handleStageOne(task, brokenBlock);
        task.setIntermediaryBlock(Block.BEDROCK);
        task.setReviveBlock(task.getInitialMinedBlock());
        return task;
    }

    @Override
    public List<Material> getMineableBlocks(Instance instance, Point point) {
        return Stream.of(super.getMineableBlocks(instance, point), GEMSTONES, METALS).flatMap(List::stream).toList();
    }
}
