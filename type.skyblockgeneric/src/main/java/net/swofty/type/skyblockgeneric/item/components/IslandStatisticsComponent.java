package net.swofty.type.skyblockgeneric.item.components;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;

@Getter
@RequiredArgsConstructor
public class IslandStatisticsComponent extends SkyBlockItemComponent {
    private final ServerType serverType;
    private final ItemStatistics statistics;

    public ItemStatistics getActiveStatistics() {
        return HypixelConst.getTypeLoader().getType() == serverType ? statistics : ItemStatistics.empty();
    }
}
