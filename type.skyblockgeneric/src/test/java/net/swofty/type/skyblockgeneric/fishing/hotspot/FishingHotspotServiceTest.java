package net.swofty.type.skyblockgeneric.fishing.hotspot;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FishingHotspotServiceTest {
    private InstanceContainer island;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @BeforeEach
    void createPond() {
        island = MinecraftServer.getInstanceManager().createInstanceContainer();
        island.loadChunk(0, 0).join();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                island.setBlock(x, 63, z, Block.STONE);
                island.setBlock(x, 64, z, Block.WATER);
            }
        }
    }

    @AfterEach
    void cleanup() {
        FishingHotspotService.clear();
        MinecraftServer.getInstanceManager().unregisterInstance(island);
    }

    @Test
    void appearsOnTheSurfaceOfOpenWater() {
        assertEquals(new Pos(8.5, 65, 8.5), FishingHotspotService.openWaterAt(island, FishingMedium.WATER, 8, 8));
        assertNull(FishingHotspotService.openWaterAt(island, FishingMedium.LAVA, 8, 8));
        assertNull(FishingHotspotService.openWaterAt(island, FishingMedium.WATER, 0, 0), "chunk border is not loaded");
        assertNull(FishingHotspotService.openWaterAt(island, FishingMedium.WATER, 40, 40), "chunk is not loaded");

        island.setBlock(9, 65, 8, Block.OAK_PLANKS);
        assertNull(FishingHotspotService.openWaterAt(island, FishingMedium.WATER, 8, 8), "a pier covers the water");
    }

    @Test
    void grantsExactlyOneBuffInsideItsRing() {
        HotspotDefinition definition = definition();
        ActiveHotspot hotspot = FishingHotspotService.spawn(island, definition, new Pos(8.5, 65, 8.5), 0);

        assertNotNull(hotspot);
        assertEquals(definition.buffs().getOverall(hotspot.statistic()), hotspot.amount());
        assertSame(hotspot, FishingHotspotService.getHotspotAt(island, FishingMedium.WATER, new Pos(11, 64.9, 8.5)));
        assertNull(FishingHotspotService.getHotspotAt(island, FishingMedium.WATER, new Pos(14, 64.9, 8.5)));
        assertNull(FishingHotspotService.getHotspotAt(island, FishingMedium.LAVA, new Pos(8.5, 65, 8.5)));
    }

    @Test
    void fadesAwayAfterItsDuration() {
        FishingHotspotService.spawn(island, definition(), new Pos(8.5, 65, 8.5), 0);

        FishingHotspotService.tick(island, List.of(), 239_999);
        assertNotNull(FishingHotspotService.getHotspotAt(island, FishingMedium.WATER, new Pos(8.5, 65, 8.5)));
        FishingHotspotService.tick(island, List.of(), 240_000);
        assertNull(FishingHotspotService.getHotspotAt(island, FishingMedium.WATER, new Pos(8.5, 65, 8.5)));
    }

    @Test
    void doesNotOverlapAnotherHotspot() {
        HotspotDefinition definition = definition();
        assertNotNull(findPosition(definition));
        FishingHotspotService.spawn(island, definition, new Pos(8.5, 65, 8.5), 0);
        assertNull(findPosition(definition));
    }

    private Pos findPosition(HotspotDefinition definition) {
        for (int i = 0; i < 100; i++) {
            Pos position = FishingHotspotService.findPosition(island, definition);
            if (position != null) return position;
        }
        return null;
    }

    private static HotspotDefinition definition() {
        ItemStatistics buffs = ItemStatistics.builder()
                .withBase(ItemStatistic.FISHING_SPEED, 15D)
                .withBase(ItemStatistic.SEA_CREATURE_CHANCE, 5D)
                .build();
        return new HotspotDefinition("TEST", "Hotspot", "SKYBLOCK_BACKWATER_BAYOU", List.of(), FishingMedium.WATER, 2, 240,
                buffs, List.of(), List.of());
    }
}
