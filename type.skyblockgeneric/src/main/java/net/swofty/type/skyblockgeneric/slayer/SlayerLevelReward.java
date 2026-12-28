package net.swofty.type.skyblockgeneric.slayer;

import java.util.List;
import java.util.Map;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;

public record SlayerLevelReward(
    int level,
    int requiredXp,
    String title,
    int skyblockXp,
    Map<ItemStatistic, Double> statistics,
    int bossMagicFind,
    List<ItemType> items,
    List<ItemType> recipes
) {
}
