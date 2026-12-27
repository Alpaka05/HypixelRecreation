package net.swofty.type.skyblockgeneric.block.blocks;

import lombok.NonNull;
import net.minestom.server.coordinate.Point;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.tag.Tag;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.block.BlockType;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.BlockBreakable;
import net.swofty.type.skyblockgeneric.block.impl.BlockInteractable;
import net.swofty.type.skyblockgeneric.block.impl.CustomSkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.placement.states.state.Facing;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIMinionStorage;
import net.swofty.type.skyblockgeneric.minion.IslandMinionData;
import net.swofty.type.skyblockgeneric.minion.MinionStorage;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;

public class BlockMinionStorage implements CustomSkyBlockBlock, BlockInteractable, BlockBreakable {
    private static final Tag<String> TYPE_TAG = Tag.String("minion_storage");
    /** The order in which a chest looks for its minion. */
    private static final List<BlockFace> SIDES = List.of(BlockFace.SOUTH, BlockFace.WEST, BlockFace.NORTH, BlockFace.EAST);

    @Override
    public @NonNull Block getDisplayMaterial() {
        return Block.CHEST;
    }

    @Override
    public @NonNull Boolean shouldPlace(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    @Override
    public @NonNull Boolean shouldDestroy(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    public static @Nullable MinionStorage getStorage(Block block) {
        String type = block.getTag(TYPE_TAG);
        return type == null ? null : MinionStorage.valueOf(type);
    }

    public static boolean isNextToStorage(Instance instance, Point position) {
        return SIDES.stream().anyMatch(side -> getStorage(instance.getBlock(position.relative(side))) != null);
    }

    public static void place(PlayerBlockPlaceEvent event, SkyBlockPlayer player, MinionStorage storage) {
        IslandMinionData minions = player.getSkyBlockIsland().getMinionData();
        Point position = event.getBlockPosition();

        String refusal = refusePlacement(event.getInstance(), minions, position);
        if (refusal != null) {
            player.sendMessage(Text.key("gui_minion_storage." + refusal));
            event.setCancelled(true);
            return;
        }

        adjacentMinions(minions, position).stream().filter(minion -> minion.getStorage() == null).findFirst()
                .ifPresent(minion -> minion.setStorage(new IslandMinionData.Storage(storage, position.asPos())));
        event.setBlock(new SkyBlockBlock(BlockType.MINION_STORAGE, Facing.fromYaw(player.getPosition().yaw())).toBlock()
                .withTag(TYPE_TAG, storage.name()));
    }

    static @Nullable String refusePlacement(Instance instance, IslandMinionData minions, Point position) {
        for (BlockFace side : SIDES) {
            Block neighbour = instance.getBlock(position.relative(side));
            if (getStorage(neighbour) != null) return "next_to_storage";
            if (neighbour.compare(Block.CHEST)) return "next_to_chest";
            if (neighbour.compare(Block.TRAPPED_CHEST)) return "next_to_trapped_chest";
        }

        List<IslandMinionData.IslandMinion> adjacent = adjacentMinions(minions, position);
        if (adjacent.isEmpty()) return "no_minion";
        if (adjacent.stream().allMatch(minion -> minion.getStorage() != null)) return "already_has_chest";
        return null;
    }

    /** Gives a newly placed minion the chest that a picked up minion left behind. */
    public static void claimAdjacentStorage(Instance instance, IslandMinionData minions, IslandMinionData.IslandMinion minion) {
        for (BlockFace side : SIDES) {
            Point position = minion.getPosition().relative(side);
            MinionStorage storage = getStorage(instance.getBlock(position));
            if (storage == null || minions.getByStorage(position) != null) continue;
            minion.setStorage(new IslandMinionData.Storage(storage, position.asPos()));
            return;
        }
    }

    private static List<IslandMinionData.IslandMinion> adjacentMinions(IslandMinionData minions, Point position) {
        return SIDES.stream().map(side -> minions.getAt(position.relative(side))).filter(Objects::nonNull).toList();
    }

    @Override
    public void onInteract(PlayerBlockInteractEvent event, SkyBlockBlock block) {
        event.setBlockingItemUse(true);
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        IslandMinionData.IslandMinion minion = player.getSkyBlockIsland().getMinionData().getByStorage(event.getBlockPosition());
        if (minion != null) player.openView(new GUIMinionStorage(minion));
    }

    @Override
    public void onBreak(PlayerBlockBreakEvent event, SkyBlockBlock block) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        MinionStorage storage = getStorage(event.getBlock());
        if (storage != null) player.addAndUpdateItem(storage.getItemType());

        IslandMinionData.IslandMinion minion = player.getSkyBlockIsland().getMinionData().getByStorage(event.getBlockPosition());
        if (minion != null) minion.detachStorage().forEach(item -> minion.collect(player, item));
    }
}
