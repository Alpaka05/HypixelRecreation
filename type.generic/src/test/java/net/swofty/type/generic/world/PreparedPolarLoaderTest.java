package net.swofty.type.generic.world;

import net.hollowcube.polar.PolarLoader;
import net.hollowcube.polar.PolarWorld;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.CachedPacket;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PreparedPolarLoaderTest {

    @BeforeAll
    static void initServer() {
        MinecraftServer.init();
    }

    @Test
    void preparedChunksAreOnlyLoadedOnRequest() {
        PreparedPolarLoader loader = new PreparedPolarLoader(Path.of("unused.polar"), world());
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(loader);

        loader.prepare(instance, Vec.ZERO);
        assertTrue(instance.getChunks().isEmpty());

        Chunk chunk = instance.loadChunk(1, 0).join();
        assertTrue(((CachedPacket) chunk.getFullDataPacket()).isValid());
        assertEquals(Block.STONE, instance.getBlock(16, 10, 0));
        assertEquals(1, instance.getChunks().size());
    }

    @Test
    void anUnloadedChunkIsReadFromTheWorldAgain() {
        PreparedPolarLoader loader = new PreparedPolarLoader(Path.of("unused.polar"), world());
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer(loader);
        loader.prepare(instance, Vec.ZERO);

        Chunk first = instance.loadChunk(0, 0).join();
        instance.unloadChunk(first);
        Chunk second = instance.loadChunk(0, 0).join();

        assertNotSame(first, second);
        assertEquals(Block.STONE, instance.getBlock(0, 10, 0));
    }

    private static PolarWorld world() {
        PolarWorld world = new PolarWorld();
        InstanceContainer source = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = 0; x < 2; x++) {
            source.loadChunk(x, 0).join();
            source.setBlock(x * 16, 10, 0, Block.STONE);
        }
        new PolarLoader(world).saveInstance(source);
        return world;
    }
}
