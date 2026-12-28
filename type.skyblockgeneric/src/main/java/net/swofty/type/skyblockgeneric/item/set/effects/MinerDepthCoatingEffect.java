package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;

public final class MinerDepthCoatingEffect extends ArmorSetEffect {
    @Override
    public String getName() { return "Depth Coating"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.ABILITY; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Doubles this piece's <a>❈ Defense <7>while",
                "on Mining Islands.");
    }

    @Override
    public int getRequiredPieces(ArmorSetContext context) { return 1; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        return isOn(ServerType.SKYBLOCK_GOLD_MINE, ServerType.SKYBLOCK_DEEP_CAVERNS, ServerType.SKYBLOCK_DWARVEN_MINES)
                ? baseStatistic(DEFENSE, armorStatistics(context).getBase(DEFENSE)) : ItemStatistics.empty();
    }
}
