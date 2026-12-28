package net.swofty.type.skyblockgeneric.fishing.hotspot;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingHotspotServiceTest {
    private static final String HUB = "SKYBLOCK_HUB";
    private final Random random = new Random(3);

    @Test
    void keepsTheConfiguredNumberActiveOnThisServerOnly() {
        List<ActiveHotspot> active = rotate(List.of(), definition(2, point(HUB, 0), point(HUB, 100), point(HUB, 200), point("SKYBLOCK_PARK", 300)), 0);

        assertEquals(2, active.size());
        assertNotEquals(active.get(0).point(), active.get(1).point());
        assertTrue(active.stream().allMatch(hotspot -> hotspot.point().serverType().equals(HUB)));
    }

    @Test
    void movesToAnotherSpotAfterItExpires() {
        HotspotDefinition definition = definition(1, point(HUB, 0), point(HUB, 100));
        List<ActiveHotspot> first = rotate(List.of(), definition, 0);

        assertEquals(first, rotate(first, definition, 239_999));
        List<ActiveHotspot> second = rotate(first, definition, 240_000);
        assertEquals(1, second.size());
        assertNotEquals(first.getFirst().point(), second.getFirst().point());
    }

    @Test
    void grantsOneBuffAndNoTrophyChanceInWater() {
        for (int i = 0; i < 200; i++) {
            ActiveHotspot hotspot = rotate(List.of(), definition(1, point(HUB, 0)), 0).getFirst();
            assertTrue(hotspot.buff() == ItemStatistic.FISHING_SPEED && hotspot.amount() == 15
                || hotspot.buff() == ItemStatistic.SEA_CREATURE_CHANCE && hotspot.amount() == 5, hotspot.toString());
        }
    }

    @Test
    void coversTheRingAroundItsPoint() {
        ActiveHotspot hotspot = rotate(List.of(), definition(1, point(HUB, 0)), 0).getFirst();

        assertTrue(hotspot.contains(new Pos(4.9, 60, 0)));
        assertFalse(hotspot.contains(new Pos(5.1, 60, 0)));
    }

    private List<ActiveHotspot> rotate(List<ActiveHotspot> current, HotspotDefinition definition, long now) {
        return FishingHotspotService.rotate(current, List.of(definition), HUB, now, random);
    }

    private static HotspotDefinition definition(int maxActive, HotspotDefinition.SpawnPoint... points) {
        ItemStatistics buffs = ItemStatistics.builder()
            .withBase(ItemStatistic.FISHING_SPEED, 15D)
            .withBase(ItemStatistic.SEA_CREATURE_CHANCE, 5D)
            .withBase(ItemStatistic.TROPHY_FISH_CHANCE, 5D)
            .build();
        return new HotspotDefinition("TEST", "Hotspot", List.of(), FishingMedium.WATER, maxActive, 240, buffs, List.of(), List.of(points));
    }

    private static HotspotDefinition.SpawnPoint point(String serverType, double x) {
        return new HotspotDefinition.SpawnPoint(serverType, x, 60, 0);
    }
}
