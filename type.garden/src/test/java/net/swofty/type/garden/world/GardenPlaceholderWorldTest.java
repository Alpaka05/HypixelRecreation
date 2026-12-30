package net.swofty.type.garden.world;

import net.hollowcube.polar.PolarLoader;
import net.hollowcube.polar.PolarReader;
import net.hollowcube.polar.PolarWorld;
import net.hollowcube.polar.PolarWriter;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GardenPlaceholderWorldTest {
    private static InstanceContainer garden;

    @BeforeAll
    static void generate() {
        if (MinecraftServer.process() == null) MinecraftServer.init();
        garden = MinecraftServer.getInstanceManager().createInstanceContainer();
        garden.setGenerator(unit -> GardenPlaceholderWorld.generate(unit, new WorldBuildLimits(-240, 239, -240, 239)));
    }

    @Test
    void carriesTheSpawnAndTheVisitors() {
        assertEquals(Block.GRASS_BLOCK, blockAt(-6, 70, 17));
        assertEquals(Block.AIR, blockAt(-6, 71, 17));
        assertEquals(Block.OAK_PLANKS, blockAt(5, 71, -18));
        assertEquals(Block.AIR, blockAt(5, 72, -18));
    }

    @Test
    void hasWaterForCansAndBuckets() {
        assertEquals(Block.WATER, blockAt(15, 70, -19));
        assertEquals(Block.DIRT, blockAt(15, 69, -19));
    }

    /** What players build has to survive although the ground itself is only generated. */
    @Test
    void keepsWhatWasBuiltOnIt() {
        PolarWorld world = new PolarWorld();
        InstanceContainer first = placeholder(world);
        first.loadChunk(0, 0).join();
        first.setBlock(1, 71, 1, Block.WHEAT.withProperty("age", "7"));
        new PolarLoader(world).saveInstance(first);

        InstanceContainer second = placeholder(PolarReader.read(PolarWriter.write(world)));
        second.loadChunk(0, 0).join();
        second.loadChunk(3, 3).join();
        assertEquals("7", second.getBlock(1, 71, 1).getProperty("age"));
        assertEquals(Block.GRASS_BLOCK, second.getBlock(1, 70, 1));
        assertEquals(Block.GRASS_BLOCK, second.getBlock(50, 70, 50));
    }

    private static InstanceContainer placeholder(PolarWorld world) {
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setChunkLoader(new PolarLoader(world));
        instance.setGenerator(unit -> GardenPlaceholderWorld.generate(unit, new WorldBuildLimits(-240, 239, -240, 239)));
        return instance;
    }

    @Test
    void endsWithThePlots() {
        assertEquals(Block.GRASS_BLOCK, blockAt(239, 70, -240));
        assertEquals(Block.AIR, blockAt(240, 70, 0));
    }

    private static Block blockAt(int x, int y, int z) {
        garden.loadChunk(x >> 4, z >> 4).join();
        return garden.getBlock(x, y, z);
    }
}
