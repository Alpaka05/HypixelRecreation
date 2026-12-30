package net.swofty.type.skyblockgeneric.building;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.garden.SkyBlockEditableWorldHandle;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PlaceEventComponent;
import net.swofty.type.skyblockgeneric.item.components.PlaceableComponent;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Which blocks the building tools may touch, and which item each of them is worth. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BuildingBlocks {
    public static final Tag<Boolean> PLAYER_PLACED_TAG = Tag.Boolean("player_placed");
    private static final String AGE = "age";
    /** Crops, beds, blocks that stand for several items and blocks that hold something. */
    private static final Set<String> UNSUPPORTED_PROPERTIES = Set.of(AGE, "part", "layers", "candles", "pickles", "eggs",
            "flower_amount", "segment_amount", "bites", "charges", "level");
    private static final Set<String> TALL_BLOCK_HALVES = Set.of("upper", "lower");

    public static boolean isBuildingWorld(SkyBlockPlayer player) {
        return player.getEditableWorldHandle() != null;
    }

    /** Guests, positions outside of the island and minions are off limits. */
    public static boolean canEdit(SkyBlockPlayer player, Point position) {
        Instance instance = player.getInstance();
        SkyBlockEditableWorldHandle world = player.getEditableWorldHandle();
        if (player.isGuest() || world == null || !world.canEdit(position) || !instance.isChunkLoaded(position)) return false;
        if (position.blockY() < instance.getCachedDimensionType().minY()
                || position.blockY() >= instance.getCachedDimensionType().maxY()) return false;
        return !HypixelConst.isIslandServer() || player.getSkyBlockIsland().getMinionData() == null
                || player.getSkyBlockIsland().getMinionData().getAt(position) == null;
    }

    /** The item a block was placed with, or null if the building tools cannot handle it. */
    public static @Nullable ItemType itemOf(Block block) {
        if (block.air() || block.liquid() || block.registry().isBlockEntity() || block.handler() != null
                || block.withTag(PLAYER_PLACED_TAG, null).hasNbt()) return null;
        Map<String, String> properties = block.properties();
        if (properties.keySet().stream().anyMatch(UNSUPPORTED_PROPERTIES::contains)
                || TALL_BLOCK_HALVES.contains(properties.getOrDefault("half", ""))) return null;

        if (block.registry().material() == null) return null;
        SkyBlockItem item = MineableBlock.asBrokenItem(block.registry().material());
        if (!item.hasComponent(PlaceableComponent.class) || item.hasComponent(PlaceEventComponent.class)
                || item.getComponent(PlaceableComponent.class).getBlockType() != null) return null;
        return item.getItemType();
    }

    /** A double slab consists of two slabs. */
    public static int itemsPerBlock(Block block) {
        return "double".equals(block.getProperty("type")) ? 2 : 1;
    }

    /** The same block as if a player had placed it, without the water that was in it. */
    public static Block copyOf(Block block) {
        Block copy = block.properties().containsKey("waterlogged") ? block.withProperty("waterlogged", "false") : block;
        return copy.withTag(PLAYER_PLACED_TAG, true);
    }

    public static boolean isPlayerPlaced(Block block) {
        return Boolean.TRUE.equals(block.getTag(PLAYER_PLACED_TAG));
    }

    public static boolean isBelowCrop(Instance instance, Point position) {
        return instance.getBlock(position.add(0, 1, 0)).properties().containsKey(AGE);
    }

    /** Gives a pile of items stack by stack. */
    static void give(SkyBlockPlayer player, ItemType type, int amount) {
        int stackSize = new SkyBlockItem(type).getMaterial().maxStackSize();
        for (int left = amount; left > 0; left -= stackSize) {
            player.addAndUpdateItem(new SkyBlockItem(type, Math.min(left, stackSize)));
        }
    }

    record Change(Point position, Block block) {
    }

    /** What the last use of a building tool changed, until it can no longer be undone. */
    record Undo(Instance instance, ItemType type, List<Change> changes, long expiresAt) {
        private static final long LIFETIME_MILLIS = 60_000;

        Undo(Instance instance, ItemType type, List<Change> changes) {
            this(instance, type, List.copyOf(changes), System.currentTimeMillis() + LIFETIME_MILLIS);
        }

        static @Nullable Undo take(SkyBlockPlayer player, Tag<Undo> tag) {
            Undo undo = player.getTag(tag);
            player.removeTag(tag);
            return undo == null || undo.instance() != player.getInstance()
                    || System.currentTimeMillis() > undo.expiresAt() ? null : undo;
        }
    }
}
