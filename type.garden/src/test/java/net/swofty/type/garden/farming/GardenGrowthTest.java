package net.swofty.type.garden.farming;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GardenGrowthTest {
    private static final Point PLANT = new BlockVec(8, 71, 8);
    private InstanceContainer garden;

    @BeforeEach
    void createWorld() {
        if (MinecraftServer.process() == null) MinecraftServer.init();
        garden = MinecraftServer.getInstanceManager().createInstanceContainer();
        garden.setGenerator(unit -> unit.modifier().fillHeight(60, 71, Block.DIRT));
        garden.loadChunk(0, 0).join();
    }

    private void grow(GardenCrop crop, int times) {
        for (int i = 0; i < times; i++) GardenGrowth.grow(garden, PLANT, garden.getBlock(PLANT), crop);
    }

    @Test
    void everyPlantIsRecognizedByItsBlock() {
        for (GardenCrop crop : GardenCrop.values()) {
            assertSame(crop, GardenCrop.byBlock(crop.getBlock()), crop.name());
            assertSame(crop, GardenCrop.bySeed(crop.getSeed()), crop.name());
            assertNotNull(crop.getSeed(), crop.name());
        }
        assertNull(GardenCrop.byBlock(Block.PUMPKIN));
    }

    @Test
    void wheatRipensAndStops() {
        garden.setBlock(PLANT, Block.WHEAT);
        grow(GardenCrop.WHEAT, 10);
        assertEquals("7", garden.getBlock(PLANT).getProperty("age"));
        assertTrue(GardenCrop.WHEAT.isRipe(garden.getBlock(PLANT)));
    }

    @Test
    void sugarCaneStopsAtThreeBlocks() {
        garden.setBlock(PLANT, Block.SUGAR_CANE);
        grow(GardenCrop.SUGAR_CANE, 5);
        assertTrue(garden.getBlock(PLANT.add(0, 2, 0)).compare(Block.SUGAR_CANE));
        assertTrue(garden.getBlock(PLANT.add(0, 3, 0)).air());
    }

    @Test
    void aStemBearsOnePumpkinAtATime() {
        garden.setBlock(PLANT, Block.PUMPKIN_STEM);
        grow(GardenCrop.PUMPKIN, 100);
        assertEquals(1, Stream.of(PLANT.add(1, 0, 0), PLANT.add(-1, 0, 0), PLANT.add(0, 0, 1), PLANT.add(0, 0, -1))
                .filter(side -> garden.getBlock(side).compare(Block.PUMPKIN)).count());
        assertTrue(garden.getBlock(PLANT).compare(Block.PUMPKIN_STEM));
    }

    @Test
    void flowersBloom() {
        garden.setBlock(PLANT, Block.SUNFLOWER.withProperty("half", "lower"));
        grow(GardenCrop.SUNFLOWER, 2);
        assertEquals("upper", garden.getBlock(PLANT.add(0, 1, 0)).getProperty("half"));
        assertSame(GardenCrop.SUNFLOWER, GardenCrop.bySeed(ItemType.MOONFLOWER));
    }

    @Test
    void waterWithinFourBlocksKeepsFarmlandWet() {
        Point farmland = PLANT.sub(0, 1, 0);
        garden.setBlock(farmland, Block.FARMLAND);
        GardenGrowth.randomTick(garden, farmland, 1);
        assertEquals("0", garden.getBlock(farmland).getProperty("moisture"));
        garden.setBlock(farmland.add(4, 0, 0), Block.WATER);
        GardenGrowth.randomTick(garden, farmland, 1);
        assertEquals("7", garden.getBlock(farmland).getProperty("moisture"));
    }
}
