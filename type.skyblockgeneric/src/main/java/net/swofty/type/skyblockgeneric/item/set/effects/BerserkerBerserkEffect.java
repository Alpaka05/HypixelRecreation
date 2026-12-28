package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

public final class BerserkerBerserkEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Berserk"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.TIERED; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of(
                "Reduces your health and defense by",
                "half and reduces the cost of",
                "health-consuming abilities by <red>" + Math.round(healthCostReduction(context) * 100) + "%</red>."
        );
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 2; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return ItemStatistics.builder()
                .withMultiplicative(ItemStatistic.HEALTH, 0.5)
                .withMultiplicative(ItemStatistic.DEFENSE, 0.5)
                .build();
    }

    public static double healthCostMultiplier(SkyBlockPlayer player) {
        ArmorSetContext context = ArmorSetContext.of(ArmorSetRegistry.BERSERKER, player);
        return context.wornPieces() < 2 ? 1 : 1 - healthCostReduction(context);
    }

    private static double healthCostReduction(ArmorSetContext context) {
        return context.tierValue(0.2, 0.2, 0.4, 0.6);
    }
}
