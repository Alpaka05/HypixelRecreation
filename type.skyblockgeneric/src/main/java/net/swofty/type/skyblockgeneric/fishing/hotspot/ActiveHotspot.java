package net.swofty.type.skyblockgeneric.fishing.hotspot;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.entity.hologram.ServerHolograms;

public record ActiveHotspot(
    HotspotDefinition definition,
    Instance instance,
    Pos position,
    ItemStatistic statistic,
    double amount,
    long expiresAt,
    ServerHolograms.ExternalHologram hologram
) {
    public boolean contains(Instance instance, Pos bobber) {
        return this.instance == instance
            && position.distanceSquared(bobber) <= FishingHotspotService.RADIUS * FishingHotspotService.RADIUS;
    }
}
