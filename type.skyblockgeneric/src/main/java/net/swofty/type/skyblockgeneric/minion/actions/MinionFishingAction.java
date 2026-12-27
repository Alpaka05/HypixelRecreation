package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
public class MinionFishingAction extends MinionAction {
    private final SkyBlockLootTable drops;

    @Override
    protected @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island) {
        List<Pos> missingWater = waterPositions(minion).stream().filter(pos -> island.getBlock(pos).air()).toList();
        if (missingWater.isEmpty()) return null;

        Pos toFill = MathUtility.getRandomElement(missingWater);
        return new Work(toFill, () -> {
            if (island.getBlock(toFill).air()) island.setBlock(toFill, Block.WATER);
        });
    }

    @Override
    protected @NotNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island) {
        return new Work(MathUtility.getRandomElement(waterPositions(minion)), () -> {
        });
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return roll(drops);
    }

    @Override
    public @NotNull Block getIdealBlock(int offsetX, int offsetZ) {
        return Block.WATER;
    }

    private static List<Pos> waterPositions(IslandMinionData.IslandMinion minion) {
        return MathUtility.getRangeExcludingSelf(minion.getPosition().sub(0, 1, 0), 2 + minion.getBonusRange());
    }
}
