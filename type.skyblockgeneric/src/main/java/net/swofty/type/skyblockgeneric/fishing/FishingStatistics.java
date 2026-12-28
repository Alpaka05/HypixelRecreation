package net.swofty.type.skyblockgeneric.fishing;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.FishingBaitComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingStatistics {

    /** The held rod is already part of the player's statistics; its parts, the bait and the hotspot are not. */
    public static ItemStatistics collect(SkyBlockPlayer player, SkyBlockItem rod, @Nullable FishingBaitComponent bait,
                                         ItemStatistics hotspotBuffs) {
        ItemStatistics total = ItemStatistics.add(player.getStatistics().allStatistics(), FishingRodPartService.getStatistics(rod));
        total = ItemStatistics.add(total, hotspotBuffs);
        SkyBlockItem baitItem = bait == null ? null : FishingItemSupport.getItem(bait.getItemId());
        return baitItem == null ? total : ItemStatistics.add(total, baitItem.getAttributeHandler().getStatistics());
    }

    /** Fishing Speed is capped per island, which can be above the global cap of {@link ItemStatistics#getOverall}. */
    public static double uncapped(ItemStatistics statistics, ItemStatistic statistic) {
        return statistics.getBase(statistic) * statistics.getAdditive(statistic) * statistics.getMultiplicative(statistic);
    }

    public static double fishingSpeedCap(@Nullable ServerType serverType) {
        return switch (serverType) {
            case SKYBLOCK_HUB -> 100;
            case SKYBLOCK_BACKWATER_BAYOU -> 200;
            case SKYBLOCK_CRIMSON_ISLE -> 350;
            case null, default -> 300;
        };
    }

    public static double seaCreatureChance(double chance, @Nullable ServerType serverType) {
        return switch (serverType) {
            case SKYBLOCK_ISLAND, SKYBLOCK_GARDEN -> chance / 4;
            case null, default -> chance;
        };
    }
}
