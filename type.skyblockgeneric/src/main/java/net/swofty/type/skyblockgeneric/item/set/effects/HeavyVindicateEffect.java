package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.SPEED;

public final class HeavyVindicateEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Vindicate"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Grants <f>+1 walk speed <7>for every <a>50",
                "defense that you have.");
    }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        return total.addBase(SPEED, Math.floor(Math.max(0, total.getOverall(DEFENSE)) / 50));
    }
}
