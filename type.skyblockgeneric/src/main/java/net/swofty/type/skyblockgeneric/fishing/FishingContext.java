package net.swofty.type.skyblockgeneric.fishing;

import java.util.Collection;
import net.minestom.server.coordinate.Pos;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.FishingBaitComponent;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

public record FishingContext(
    SkyBlockPlayer player,
    SkyBlockItem rod,
    FishingMedium medium,
    @Nullable FishingBaitComponent bait,
    @Nullable FishingRodPartComponent hook,
    @Nullable FishingRodPartComponent line,
    @Nullable FishingRodPartComponent sinker,
    @Nullable String regionId,
    Pos hookPosition,
    boolean hotspotActive,
    ItemStatistics hotspotBuffs,
    long castDurationMs,
    @Nullable ServerType serverType
) {
    public FishingContext(SkyBlockPlayer player, SkyBlockItem rod, FishingMedium medium, @Nullable FishingBaitComponent bait,
                          @Nullable FishingRodPartComponent hook, @Nullable FishingRodPartComponent line,
                          @Nullable FishingRodPartComponent sinker, @Nullable String regionId, Pos hookPosition,
                          boolean hotspotActive, ItemStatistics hotspotBuffs, long castDurationMs) {
        this(player, rod, medium, bait, hook, line, sinker, regionId, hookPosition, hotspotActive, hotspotBuffs,
            castDurationMs, null);
    }

    /** Matches a region id such as {@code BACKWATER_BAYOU}, or the name of the whole island the player is on. */
    public boolean isIn(Collection<String> locations) {
        return regionId != null && locations.contains(regionId)
            || serverType != null && locations.contains(serverType.skyblockName());
    }
}
