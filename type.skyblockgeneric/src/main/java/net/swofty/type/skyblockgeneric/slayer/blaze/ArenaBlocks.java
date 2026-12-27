package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minestom.server.coordinate.Point;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks one Inferno Demonlord has changed around it, and what was there before.
 *
 * <p>Bosses fight next to each other, so a block belongs to at most one of them: a second boss
 * would otherwise take the first one's fire for the original floor and leave it behind.
 */
public final class ArenaBlocks {
    private static final Set<Key> CLAIMED = ConcurrentHashMap.newKeySet();

    private final Instance instance;
    private final Map<Key, Block> originals = new ConcurrentHashMap<>();

    public ArenaBlocks(Instance instance) {
        this.instance = instance;
    }

    public Instance instance() {
        return instance;
    }

    /** Changes a block; false if some boss is already using it. */
    public boolean place(Point point, Block block) {
        Key key = key(point);
        if (!CLAIMED.add(key)) {
            return false;
        }
        originals.put(key, instance.getBlock(point));
        instance.setBlock(point, block);
        return true;
    }

    public void restore(Point point) {
        restore(key(point));
    }

    public void restoreAll() {
        List.copyOf(originals.keySet()).forEach(this::restore);
    }

    /** Whether {@code point} is untouched ground with {@code height} blocks of free air above it. */
    public boolean isFloor(Point point, int height) {
        if (!instance.isChunkLoaded(point) || CLAIMED.contains(key(point)) || !instance.getBlock(point).solid()) {
            return false;
        }
        for (int i = 1; i <= height; i++) {
            Point above = point.add(0, i, 0);
            if (CLAIMED.contains(key(above)) || !instance.getBlock(above).air()) {
                return false;
            }
        }
        return true;
    }

    /** The floor block nearest to foot level at {@code at}, from two blocks up to four down. */
    public @Nullable Point findFloor(Point at, int height) {
        for (int dy = 2; dy >= -4; dy--) {
            Point candidate = new Vec(at.blockX(), at.blockY() + dy - 1, at.blockZ());
            if (isFloor(candidate, height)) {
                return candidate;
            }
        }
        return null;
    }

    private void restore(Key key) {
        Block original = originals.remove(key);
        if (original != null) {
            instance.setBlock(key.x(), key.y(), key.z(), original);
            CLAIMED.remove(key);
        }
    }

    private Key key(Point point) {
        return new Key(instance, point.blockX(), point.blockY(), point.blockZ());
    }

    private record Key(Instance instance, int x, int y, int z) {
    }
}
