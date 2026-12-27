package net.swofty.type.skyblockgeneric.item.set.effects;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetBonusType;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetEffect;

import java.util.List;
import java.util.Set;

public final class RadioactiveEffect extends ArmorSetEffect {
    private static final double MAX_STRENGTH = 1_000;

    @Override
    public String getName() { return "Radioactive"; }

    @Override
    public ArmorSetBonusType getType() { return ArmorSetBonusType.PIECE; }

    @Override
    public List<String> getDescription(ArmorSetContext context) {
        return List.of("Gain <sbstat:critical_damage:+1> per <sbstat:strength:10>. <dark_gray>(Max 1,000 Strength)</dark_gray>");
    }

    @Override
    public Set<ItemType> getRequiredItems() { return Set.of(ItemType.TARANTULA_HELMET); }

    @Override
    public ItemStatistics convertStatistics(ItemStatistics total) {
        double strength = Math.clamp(total.getOverall(ItemStatistic.STRENGTH), 0, MAX_STRENGTH);
        return total.addBase(ItemStatistic.CRITICAL_DAMAGE, strength / 10);
    }
}
