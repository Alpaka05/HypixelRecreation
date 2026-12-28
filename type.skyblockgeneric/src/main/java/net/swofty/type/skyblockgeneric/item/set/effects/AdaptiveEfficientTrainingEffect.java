package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

public final class AdaptiveEfficientTrainingEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Efficient training"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Every <b>5 <7>Catacombs levels, this armor piece",
                "gains <a>+2% <7>stats.");
    }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return ItemStatistics.multiply(armorStatistics(context), 0.02 * (context.player().getDungeonData().catacombsLevel() / 5));
    }
}
