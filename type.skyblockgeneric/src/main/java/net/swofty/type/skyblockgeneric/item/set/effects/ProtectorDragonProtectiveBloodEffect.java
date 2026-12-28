package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.HEALTH;

public final class ProtectorDragonProtectiveBloodEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Protective Blood"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Increases the defense of each",
                "armor piece by <a>+1% ❈ Defense <7>for",
                "each missing percent of HP.");
    }

    @Override
    public ItemStatistics convertStatistics(ArmorSetContext context, ItemStatistics total) {
        double missingPercent = Math.clamp(100 - context.player().getHealth() / total.getOverall(HEALTH) * 100, 0, 100);
        double armorDefense = armorStatistics(context).getBase(DEFENSE);
        return total.addBase(DEFENSE, armorDefense * Math.floor(missingPercent) / 100);
    }
}
