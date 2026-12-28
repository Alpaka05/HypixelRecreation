package net.swofty.type.generic.world;

import net.hollowcube.polar.PolarChunk;
import net.hollowcube.polar.PolarLoader;
import net.hollowcube.polar.PolarWorld;
import net.minestom.server.coordinate.CoordConversion;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Chunk;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.ConnectionState;
import net.minestom.server.network.packet.server.CachedPacket;
import org.tinylog.Logger;

import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps decoded chunks ready until the instance asks for them. They are not added to the instance up front,
 * because mob spawning and fishing hotspots only consider chunks that are loaded.
 */
final class PreparedPolarLoader extends PolarLoader {
    private final Map<Long, Chunk> prepared = new ConcurrentHashMap<>();

    PreparedPolarLoader(Path path, PolarWorld world) {
        super(path, world);
    }

    @Override
    public Chunk loadChunk(Instance instance, int chunkX, int chunkZ) {
        Chunk chunk = prepared.remove(CoordConversion.chunkIndex(chunkX, chunkZ));
        return chunk != null ? chunk : super.loadChunk(instance, chunkX, chunkZ);
    }

    void prepare(Instance instance, Point center) {
        long started = System.currentTimeMillis();
        List<PolarChunk> chunks = world().chunks().stream()
                .sorted(Comparator.comparingInt(chunk -> Math.max(
                        Math.abs(chunk.x() - center.chunkX()), Math.abs(chunk.z() - center.chunkZ()))))
                .toList();

        for (PolarChunk data : chunks) {
            Chunk chunk = instance.getChunk(data.x(), data.z());
            if (chunk == null) {
                chunk = super.loadChunk(instance, data.x(), data.z());
                buildPacket(chunk);
                prepared.put(CoordConversion.chunkIndex(data.x(), data.z()), chunk);
                if (instance.getChunk(data.x(), data.z()) != null) {
                    prepared.remove(CoordConversion.chunkIndex(data.x(), data.z()));
                }
            } else {
                buildPacket(chunk);
            }
        }
        Logger.info("Prepared {} chunks in {}ms", chunks.size(), System.currentTimeMillis() - started);
    }

    private static void buildPacket(Chunk chunk) {
        if (chunk.getFullDataPacket() instanceof CachedPacket packet) packet.body(ConnectionState.PLAY);
    }
}
