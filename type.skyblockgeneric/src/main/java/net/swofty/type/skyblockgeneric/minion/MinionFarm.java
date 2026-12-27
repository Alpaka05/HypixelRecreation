package net.swofty.type.skyblockgeneric.minion;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.loottable.MobLootTable;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

public record MinionFarm(List<Block> soils, boolean tilled, @Nullable Block regrowingFruit,
                         GrowthRule growthRule, MobLootTable drops) implements SkyBlockMinion.MinionExpectation {
    private static final List<Block> DIRT = List.of(Block.DIRT, Block.COARSE_DIRT, Block.GRASS_BLOCK, Block.FARMLAND);
    private static final List<Block> MUSHROOM_SOIL = List.of(Block.MYCELIUM, Block.PODZOL, Block.DIRT, Block.COARSE_DIRT);
    private static final List<Block> SAND = List.of(Block.SAND, Block.RED_SAND);
    private static final List<Block> CANE_SOIL = List.of(Block.GRASS_BLOCK, Block.DIRT, Block.COARSE_DIRT, Block.PODZOL,
            Block.SAND, Block.RED_SAND, Block.WATER);
    private static final List<Block> TREE_SOIL = List.of(Block.GRASS_BLOCK, Block.DIRT, Block.COARSE_DIRT, Block.PODZOL);
    private static final Block WET_FARMLAND = Block.FARMLAND.withProperty("moisture", "7");
    private static final int TALL_PLANT_HEIGHT = 3;
    private static final int TREE_LOGS = 4;

    @FunctionalInterface
    public interface GrowthRule {
        /** The blocks stacked on top of the soil when fully grown, empty if nothing grows there. */
        List<Block> columnAt(Instance island, Pos soil, int offsetX, int offsetZ);
    }

    public record Plot(Pos base, List<Block> column) {
    }

    public static MinionFarm crop(Block grownCrop, MobLootTable drops) {
        return new MinionFarm(DIRT, true, null, (island, soil, x, z) -> List.of(grownCrop), drops);
    }

    public static MinionFarm netherWart(MobLootTable drops) {
        Block grown = Block.NETHER_WART.withProperty("age", "3");
        return new MinionFarm(List.of(Block.SOUL_SAND), false, null, (island, soil, x, z) -> List.of(grown), drops);
    }

    public static MinionFarm mushroom(MobLootTable drops) {
        return new MinionFarm(MUSHROOM_SOIL, false, null, (island, soil, x, z) ->
                List.of(isOddCell(x, z) ? Block.RED_MUSHROOM : Block.BROWN_MUSHROOM), drops);
    }

    public static MinionFarm fruit(Block stem, Block fruit, MobLootTable drops) {
        Block grownStem = stem.withProperty("age", "7");
        return new MinionFarm(DIRT, true, fruit, (island, soil, x, z) ->
                List.of(isOddCell(x, z) ? fruit : grownStem), drops);
    }

    public static MinionFarm cactus(MobLootTable drops) {
        return new MinionFarm(SAND, false, null, (island, soil, x, z) -> isOddCell(x, z)
                ? Collections.nCopies(TALL_PLANT_HEIGHT, Block.CACTUS)
                : List.of(), drops);
    }

    public static MinionFarm sugarCane(MobLootTable drops) {
        return new MinionFarm(CANE_SOIL, false, null, (island, soil, x, z) ->
                !island.getBlock(soil).compare(Block.WATER) && isNextToWater(island, soil)
                        ? Collections.nCopies(TALL_PLANT_HEIGHT, Block.SUGAR_CANE)
                        : List.of(), drops);
    }

    public static MinionFarm trees(Block log, MobLootTable drops) {
        return new MinionFarm(TREE_SOIL, false, null, (island, soil, x, z) -> x % 2 == 0 && z % 2 == 0
                ? Collections.nCopies(TREE_LOGS, log)
                : List.of(), drops);
    }

    public Block idealSoil(int offsetX, int offsetZ) {
        if (soils != CANE_SOIL) return soils.getFirst();
        boolean water = Math.abs(offsetX) == 2 && Math.abs(offsetZ) == 1 || offsetX == 0 && Math.abs(offsetZ) == 2;
        return water ? Block.WATER : Block.GRASS_BLOCK;
    }

    private static boolean isOddCell(int offsetX, int offsetZ) {
        return ((offsetX + offsetZ) & 1) == 1;
    }

    private static boolean isNextToWater(Instance island, Pos soil) {
        return island.getBlock(soil.add(1, 0, 0)).compare(Block.WATER)
                || island.getBlock(soil.add(-1, 0, 0)).compare(Block.WATER)
                || island.getBlock(soil.add(0, 0, 1)).compare(Block.WATER)
                || island.getBlock(soil.add(0, 0, -1)).compare(Block.WATER);
    }

    @Override
    public boolean meetsExpectation(Instance container, IslandMinionData.IslandMinion minion) {
        for (Pos soil : soilPositions(minion)) {
            Block block = container.getBlock(soil);
            if (soils.stream().noneMatch(block::compare)) return false;
        }
        List<Plot> plots = plots(container, minion);
        return plots.stream().anyMatch(this::isHarvestable)
                && plots.stream().allMatch(plot -> hasRoom(container, plot));
    }

    public List<Plot> plots(Instance island, IslandMinionData.IslandMinion minion) {
        Pos center = minion.getPosition();
        return soilPositions(minion).stream()
                .map(soil -> new Plot(soil.add(0, 1, 0), growthRule.columnAt(island, soil,
                        soil.blockX() - center.blockX(), soil.blockZ() - center.blockZ())))
                .filter(plot -> !plot.column().isEmpty())
                .toList();
    }

    private static List<Pos> soilPositions(IslandMinionData.IslandMinion minion) {
        return MathUtility.getRangeExcludingSelf(minion.getPosition().sub(0, 1, 0), 2 + minion.getBonusRange());
    }

    public boolean isHarvestable(Plot plot) {
        return regrowingFruit == null || isFruit(plot);
    }

    public boolean needsPlanting(Instance island, Plot plot) {
        return !isFruit(plot) && !isGrown(island, plot);
    }

    private boolean isFruit(Plot plot) {
        return plot.column().getFirst() == regrowingFruit;
    }

    private static boolean isGrown(Instance island, Plot plot) {
        for (int height = 0; height < plot.column().size(); height++) {
            if (!island.getBlock(plot.base().add(0, height, 0)).compare(plot.column().get(height))) return false;
        }
        return true;
    }

    private static boolean hasRoom(Instance island, Plot plot) {
        for (int height = 0; height < plot.column().size(); height++) {
            Block block = island.getBlock(plot.base().add(0, height, 0));
            if (!block.air() && !block.compare(plot.column().get(height))) return false;
        }
        return true;
    }

    public void plant(Instance island, Plot plot) {
        if (!hasRoom(island, plot)) return;
        if (tilled && !isFruit(plot)) {
            island.setBlock(plot.base().sub(0, 1, 0), WET_FARMLAND);
        }
        for (int height = 0; height < plot.column().size(); height++) {
            island.setBlock(plot.base().add(0, height, 0), plot.column().get(height));
        }
    }

    public void harvest(Instance island, IslandMinionData.IslandMinion minion, Plot harvested) {
        if (!hasRoom(island, harvested)) return;
        for (int height = harvested.column().size() - 1; height >= 0; height--) {
            island.setBlock(harvested.base().add(0, height, 0), Block.AIR);
        }
        if (regrowingFruit == null) return;
        plots(island, minion).stream()
                .filter(plot -> isFruit(plot) && !plot.equals(harvested) && !isGrown(island, plot))
                .forEach(plot -> plant(island, plot));
    }
}
