package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import net.swofty.type.skyblockgeneric.minion.MinionFarm;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

@AllArgsConstructor
@Getter
public class MinionFarmAction extends MinionAction {
    private final MinionFarm farm;

    @Override
    protected @Nullable Work findPlacement(IslandMinionData.IslandMinion minion, Instance island) {
        List<MinionFarm.Plot> unplanted = farm.plots(island, minion).stream()
                .filter(plot -> farm.needsPlanting(island, plot)).toList();
        if (unplanted.isEmpty()) return null;

        MinionFarm.Plot plot = MathUtility.getRandomElement(unplanted);
        return new Work(plot.base(), () -> farm.plant(island, plot));
    }

    @Override
    protected @NotNull Work findHarvest(IslandMinionData.IslandMinion minion, Instance island) {
        MinionFarm.Plot plot = MathUtility.getRandomElement(
                farm.plots(island, minion).stream().filter(farm::isHarvestable).toList());
        return new Work(plot.base(), () -> farm.harvest(island, minion, plot));
    }

    @Override
    public @NotNull Map<ItemType, Integer> rollDrops() {
        return roll(farm.drops());
    }

    @Override
    public @NotNull Block getIdealBlock(int offsetX, int offsetZ) {
        return farm.idealSoil(offsetX, offsetZ);
    }
}
