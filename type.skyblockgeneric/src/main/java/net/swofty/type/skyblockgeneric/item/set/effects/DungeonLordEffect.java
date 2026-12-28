package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.dungeon.DungeonRun;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

abstract class DungeonLordEffect extends ArmorSetEffect {
    private final ItemStatistics perMinute;

    protected DungeonLordEffect(ItemStatistics perMinute) {
        this.perMinute = perMinute;
    }

    @Override
    public String getName() { return "Dungeon Lord"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.FULL_SET; }

    @Override
    public ItemStatistics getStatistics(ArmorSetContext context) {
        DungeonRun run = context.player().getDungeonRun();
        return run == null ? ItemStatistics.empty() : ItemStatistics.multiply(perMinute, run.minutes());
    }
}
