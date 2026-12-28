package net.swofty.type.garden.world;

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
    void endsWithThePlots() {
        assertEquals(Block.GRASS_BLOCK, blockAt(239, 70, -240));
        assertEquals(Block.AIR, blockAt(240, 70, 0));
    }

    private static Block blockAt(int x, int y, int z) {
        garden.loadChunk(x >> 4, z >> 4).join();
        return garden.getBlock(x, y, z);
    }
}
