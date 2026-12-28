package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;

import java.util.List;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.CRITICAL_DAMAGE;
import static net.swofty.commons.skyblock.statistics.ItemStatistic.STRENGTH;

public final class SkeletonLordDungeonLordEffect extends DungeonLordEffect {
    public SkeletonLordDungeonLordEffect() {
        super(ItemStatistics.builder().withBase(STRENGTH, 5D).withBase(CRITICAL_DAMAGE, 10D).build());
    }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gains <sbstat:strength:+5> and <sbstat:critical_damage:+10>",
                "every minute spent in the",
                "<c>Dungeon<7>.");
    }
}
