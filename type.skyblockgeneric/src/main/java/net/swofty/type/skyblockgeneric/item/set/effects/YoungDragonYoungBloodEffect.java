package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;

public final class YoungDragonYoungBloodEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Young Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gain <f>+70 Walk Speed <7>while you are",
                "above <a>50% <7>HP.",
                "<8>+100 Walk Speed Cap");
    }

    @Override
    public ItemStatistics convertStatistics(ArmorSetContext context, ItemStatistics total) {
        return context.player().getHealth() > total.getOverall(HEALTH) / 2 ? total.addBase(SPEED, 70D) : total;
    }

    @Override
    public double getSpeedCapBonus(ArmorSetContext context) {
        return 100;
    }
}
