package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.DEFENSE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class ZombieLordDungeonLordEffect extends DungeonLordEffect {
    public ZombieLordDungeonLordEffect() {
        super(ItemStatistics.builder().withBase(STRENGTH, 10D).withBase(DEFENSE, 10D).build());
    }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gains <sbstat:strength:+10> and <sbstat:defense:+10>",
                "every minute spent in the",
                "<c>Dungeon<7>.");
    }
}
