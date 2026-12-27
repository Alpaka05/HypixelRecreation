package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.instance.Instance;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import net.swofty.type.skyblockgeneric.minion.MinionFarm;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@AllArgsConstructor
@Getter
public class MinionFarmAction extends MinionAction {
    private final MinionFarm farm;

    @Override
    public @NotNull List<SkyBlockItem> onAction(MinionActionEvent event, IslandMinionData.IslandMinion minion, Instance island) {
        List<MinionFarm.Plot> plots = farm.plots(island, minion);
        List<MinionFarm.Plot> unplanted = plots.stream().filter(plot -> farm.needsPlanting(island, plot)).toList();

        if (!unplanted.isEmpty()) {
            MinionFarm.Plot plot = MathUtility.getRandomElement(unplanted);
            event.setToLook(plot.base());
            event.setAction(() -> {
                minion.getMinionEntity().placeAnimation();
                farm.plant(island, plot);
            });
            return List.of();
        }

        MinionFarm.Plot plot = MathUtility.getRandomElement(plots.stream().filter(farm::isHarvestable).toList());
        event.setToLook(plot.base());
        event.setAction(() -> {
            minion.getMinionEntity().swingAnimation();
            farm.harvest(island, minion, plot);
        });
        return rollItems(farm.drops(), null);
    }

    @Override
    public boolean checkMaterials(IslandMinionData.IslandMinion minion, Instance island) {
        return minion.isStorageFull();
    }
}
