package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
@Getter
public class MinionMineAction extends MinionAction {
    private final Block toMine;
    private final ItemType drop;
    private final int minimumAmount;
    private final int maximumAmount;

    public MinionMineAction(Block toMine) {
        this(toMine, ItemType.get(toMine.key().value()), 1);
    }

    public MinionMineAction(Block toMine, ItemType drop, int amount) {
        this(toMine, drop, amount, amount);
    }

    @Override
    protected @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island) {
        List<Pos> gaps = minePositions(minion).stream().filter(pos -> island.getBlock(pos).air()).toList();
        if (gaps.isEmpty()) return null;

        Pos gap = MathUtility.getRandomElement(gaps);
        return new Work(gap, () -> {
            if (island.getBlock(gap).air()) island.setBlock(gap, toMine);
        });
    }

    @Override
    protected @NotNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island) {
        Pos ore = MathUtility.getRandomElement(minePositions(minion));
        return new Work(ore, () -> {
            if (island.getBlock(ore).compare(toMine)) island.setBlock(ore, Block.AIR);
        });
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return Map.of(drop, ThreadLocalRandom.current().nextInt(minimumAmount, maximumAmount + 1));
    }

    private static List<Pos> minePositions(IslandMinionData.IslandMinion minion) {
        return MathUtility.getRangeExcludingSelf(minion.getPosition().sub(0, 1, 0), 2 + minion.getBonusRange());
    }
}
