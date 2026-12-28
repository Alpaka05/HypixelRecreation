package net.swofty.type.skyblockgeneric.fishing.hotspot;

import net.minestom.server.coordinate.Point;
import net.swofty.commons.skyblock.statistics.ItemStatistic;

public record ActiveHotspot(
    HotspotDefinition definition,
    HotspotDefinition.SpawnPoint point,
    ItemStatistic buff,
    double amount,
    long expiresAt
) {
    static final double RADIUS = 5;

    public boolean contains(Point position) {
        double dx = position.x() - point.x();
        double dy = position.y() - point.y();
        double dz = position.z() - point.z();
        return dx * dx + dy * dy + dz * dz <= RADIUS * RADIUS;
    }
}
