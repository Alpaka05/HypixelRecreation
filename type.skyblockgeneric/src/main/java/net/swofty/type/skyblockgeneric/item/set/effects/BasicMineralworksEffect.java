package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.MINING_SPREAD;

public final class BasicMineralworksEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Basic Mineralworks"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants " + statistic(MINING_SPREAD, 25 * Math.max(1, context.wornPieces())) + " on <6>Ores",
                "and <9>Blocks<7>.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return baseStatistic(MINING_SPREAD, 25 * context.wornPieces());
    }
}
