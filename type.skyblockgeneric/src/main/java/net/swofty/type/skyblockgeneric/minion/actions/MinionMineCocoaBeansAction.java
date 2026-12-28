package net.swofty.type.skyblockgeneric.minion.actions;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.utils.Direction;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import net.swofty.type.skyblockgeneric.minion.SkyBlockMinion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MinionMineCocoaBeansAction extends MinionAction implements SkyBlockMinion.MinionExpectation {
    private static final int LOG_HEIGHT = 3;
    private static final int BASE_RANGE = 2;
    private static final int BEANS_PER_HARVEST = 3;
    private static final List<BlockFace> SIDES = List.of(BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST);

    private record BeanSpot(Pos position, Direction log) {
    }

    @Override
    public boolean meetsExpectation(Instance container, IslandMinionData.IslandMinion minion) {
        return getLogPositions(minion).stream().map(container::getBlock)
                .allMatch(block -> block.air() || block.compare(Block.JUNGLE_LOG) || block.compare(Block.COCOA));
    }

    @Override
    protected @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island) {
        List<BeanSpot> freeSpots = getBeanSpots(minion, island).stream()
                .filter(spot -> island.getBlock(spot.position()).air()).toList();
        if (!freeSpots.isEmpty()) {
            BeanSpot spot = MathUtility.getRandomElement(freeSpots);
            return new Work(spot.position(), () -> {
                if (island.getBlock(spot.position()).air()) island.setBlock(spot.position(), Block.COCOA
                        .withProperty("age", "2")
                        .withProperty("facing", spot.log().name().toLowerCase()));
            });
        }

        return getLogPositions(minion).stream()
                .filter(pos -> island.getBlock(pos).air())
                .findFirst()
                .map(pos -> new Work(pos, () -> {
                    if (island.getBlock(pos).air()) island.setBlock(pos, Block.JUNGLE_LOG);
                })).orElse(null);
    }

    @Override
    protected @NotNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island) {
        Pos bean = MathUtility.getRandomElement(getBeanSpots(minion, island)).position();
        return new Work(bean, () -> {
            if (island.getBlock(bean).compare(Block.COCOA)) island.setBlock(bean, Block.AIR);
        });
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return Map.of(ItemType.COCOA_BEANS, BEANS_PER_HARVEST);
    }

    @Override
    public @NotNull Block getIdealBlock(int offsetX, int offsetZ) {
        return isPillar(offsetX, offsetZ, BASE_RANGE) ? Block.JUNGLE_LOG : Block.AIR;
    }

    private static boolean isPillar(int offsetX, int offsetZ, int range) {
        return offsetX % range == 0 && offsetZ % range == 0 && (offsetX != 0 || offsetZ != 0);
    }

    private static List<Pos> getLogPositions(IslandMinionData.IslandMinion minion) {
        int range = BASE_RANGE + minion.getBonusRange();
        List<Pos> positions = new ArrayList<>();
        for (int height = 0; height < LOG_HEIGHT; height++) {
            for (Pos pos : MathUtility.getRangeExcludingSelf(minion.getPosition(), range)) {
                if (isPillar(pos.blockX() - minion.getPosition().blockX(), pos.blockZ() - minion.getPosition().blockZ(), range)) {
                    positions.add(pos.add(0, height, 0));
                }
            }
        }
        return positions;
    }

    /** Every free or planted block next to a jungle log, no matter who placed the log. */
    private static List<BeanSpot> getBeanSpots(IslandMinionData.IslandMinion minion, Instance island) {
        List<BeanSpot> spots = new ArrayList<>();
        for (Pos base : MathUtility.getRangeExcludingSelf(minion.getPosition(), BASE_RANGE + minion.getBonusRange())) {
            for (int height = 0; height < LOG_HEIGHT; height++) {
                Pos position = base.add(0, height, 0);
                Block block = island.getBlock(position);
                if (!block.air() && !block.compare(Block.COCOA)) continue;

                SIDES.stream()
                        .filter(side -> island.getBlock(position.relative(side)).compare(Block.JUNGLE_LOG))
                        .findFirst()
                        .ifPresent(side -> spots.add(new BeanSpot(position, side.toDirection())));
            }
        }
        return spots;
    }
}
