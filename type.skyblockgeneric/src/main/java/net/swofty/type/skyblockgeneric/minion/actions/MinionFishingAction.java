package net.swofty.type.skyblockgeneric.minion.actions;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.utility.MathUtility;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionAction;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@AllArgsConstructor
@Getter
public class MinionFishingAction extends MinionAction {
    private final SkyBlockLootTable drops;

    @Override
    public @NotNull List<SkyBlockItem> onAction(MinionActionEvent event, IslandMinionData.IslandMinion minion, Instance island) {
        List<Pos> positions = MathUtility.getRangeExcludingSelf(
                minion.getPosition().sub(0, 1, 0), 2 + minion.getBonusRange());
        List<Pos> missingWater = positions.stream().filter(pos -> island.getBlock(pos).air()).toList();

        if (!missingWater.isEmpty()) {
            Pos toFill = MathUtility.getRandomElement(missingWater);
            event.setToLook(toFill);
            event.setAction(() -> {
                if (!island.getBlock(toFill).air()) return;
                minion.getMinionEntity().placeAnimation();
                island.setBlock(toFill, Block.WATER);
            });
            return List.of();
        }

        event.setToLook(MathUtility.getRandomElement(positions));
        event.setAction(() -> minion.getMinionEntity().swingAnimation());
        return rollItems(drops, null);
    }

    @Override
    public boolean checkMaterials(IslandMinionData.IslandMinion minion, Instance island) {
        return minion.isStorageFull();
    }
}
