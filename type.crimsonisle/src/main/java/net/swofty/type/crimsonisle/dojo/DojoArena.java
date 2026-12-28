package net.swofty.type.crimsonisle.dojo;

import lombok.Getter;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A block area far outside the island that belongs to a single player for the length of one test.
 * Every block placed through the arena is removed again when it is released.
 */
public class DojoArena {
    public static final int LAVA_DEPTH = 6;

    private static final int CHUNK_RADIUS = 3;
    private static final int SLOT_DISTANCE = 256;
    private static final BlockVec FIRST_CENTER = new BlockVec(8_008, 150, 8_008);
    private static final BitSet USED_SLOTS = new BitSet();

    private final int slot;
    @Getter
    private final Instance instance;
    @Getter
    private final BlockVec center;
    private final Map<BlockVec, Block> blocks = new ConcurrentHashMap<>();

    private DojoArena(int slot, Instance instance) {
        this.slot = slot;
        this.instance = instance;
        this.center = new BlockVec(FIRST_CENTER.blockX() + slot * SLOT_DISTANCE, FIRST_CENTER.blockY(), FIRST_CENTER.blockZ());
    }

    public static DojoArena acquire(Instance instance) {
        synchronized (USED_SLOTS) {
            int slot = USED_SLOTS.nextClearBit(0);
            USED_SLOTS.set(slot);
            return new DojoArena(slot, instance);
        }
    }

    public CompletableFuture<Void> load() {
        List<CompletableFuture<?>> chunks = new ArrayList<>();
        int chunkX = center.chunkX();
        int chunkZ = center.chunkZ();
        for (int x = -CHUNK_RADIUS; x <= CHUNK_RADIUS; x++) {
            for (int z = -CHUNK_RADIUS; z <= CHUNK_RADIUS; z++) {
                chunks.add(instance.loadChunk(chunkX + x, chunkZ + z));
            }
        }
        return CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new));
    }

    public void release() {
        List.copyOf(blocks.keySet()).forEach(position -> set(position, Block.AIR));
        synchronized (USED_SLOTS) {
            USED_SLOTS.clear(slot);
        }
    }

    public void set(BlockVec position, Block block) {
        if (block.air()) {
            if (blocks.remove(position) == null) return;
        } else if (block.equals(blocks.put(position, block))) {
            return;
        }
        instance.setBlock(position, block);
    }

    public Block get(BlockVec position) {
        return blocks.getOrDefault(position, Block.AIR);
    }

    public BlockVec at(int x, int y, int z) {
        return new BlockVec(center.blockX() + x, center.blockY() + y, center.blockZ() + z);
    }

    public Pos standingOn(int x, int y, int z) {
        return new Pos(center.blockX() + x + 0.5, center.blockY() + y + 1, center.blockZ() + z + 0.5);
    }

    public void fillLayer(int radius, int y, Block block) {
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                set(at(x, y, z), block);
            }
        }
    }

    public boolean isBelowFloor(Pos position) {
        return position.y() < center.blockY() - LAVA_DEPTH / 2.0;
    }
}
