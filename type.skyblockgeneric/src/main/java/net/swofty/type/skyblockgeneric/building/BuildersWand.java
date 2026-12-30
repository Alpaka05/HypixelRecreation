package net.swofty.type.skyblockgeneric.building;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.UnderstandableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/** The Builder's Wand: extends connected block faces with blocks from the inventory and from its own storage. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BuildersWand {
    private static final int MAX_BLOCKS = 241;
    private static final int MAX_COUNTED_BLOCKS = 4096;
    private static final Tag<BuildingBlocks.Undo> UNDO = Tag.Transient("grand_architect_undo");

    public static boolean build(SkyBlockPlayer player, Point origin, BlockFace face) {
        if (!BuildingBlocks.isBuildingWorld(player)) {
            player.sendMessage("<c>You cannot use this item on a public island!");
            return false;
        }
        Instance instance = player.getInstance();
        ItemType type = BuildingBlocks.itemOf(instance.getBlock(origin));
        if (type == null) return false;

        List<BuildingBlocks.Change> faces = connectedFaces(player, origin.asBlockVec(), face);
        if (faces.isEmpty()) return false;
        if (faces.size() > MAX_BLOCKS) {
            player.sendMessage("<c>You may not Grand Architect that many blocks! ({}/{})", faces.size(), MAX_BLOCKS);
            return false;
        }

        int carried = player.countItem(type);
        int available = carried + stored(new SkyBlockItem(player.getItemInMainHand()), type);
        int spent = 0;
        List<BuildingBlocks.Change> placed = new ArrayList<>();
        for (BuildingBlocks.Change change : faces) {
            int cost = BuildingBlocks.itemsPerBlock(change.block());
            if (spent + cost > available) continue;
            spent += cost;
            placed.add(change);
        }
        if (placed.isEmpty()) {
            player.sendMessage("<c>You cannot place any blocks! You do not have enough blocks to place with your Builder's wand!");
            return false;
        }

        int fromInventory = Math.min(spent, carried);
        int fromStorage = spent - fromInventory;
        if (fromInventory > 0) player.takeItem(type, fromInventory);
        if (fromStorage > 0) player.updateItem(PlayerItemOrigin.MAIN_HAND, wand -> takeStored(wand, type, fromStorage));
        placed.forEach(change -> instance.setBlock(change.position(), change.block()));

        player.setTag(UNDO, new BuildingBlocks.Undo(instance, type, placed));
        player.sendMessage("<e>You built <a>{} <e>blocks! <click:run:'/undograndarchitect'><a><l>UNDO</click>", placed.size());
        return true;
    }

    /** Takes back the blocks of the last use that are still there. */
    public static void undo(SkyBlockPlayer player) {
        BuildingBlocks.Undo undo = BuildingBlocks.Undo.take(player, UNDO);
        if (undo == null) {
            player.sendMessage("<c>You have nothing to undo!");
            return;
        }
        int blocks = 0;
        int items = 0;
        for (BuildingBlocks.Change change : undo.changes()) {
            if (!BuildingBlocks.canEdit(player, change.position())
                    || !undo.instance().getBlock(change.position()).equals(change.block())) continue;
            undo.instance().setBlock(change.position(), Block.AIR);
            blocks++;
            items += BuildingBlocks.itemsPerBlock(change.block());
        }
        BuildingBlocks.give(player, undo.type(), items);
        player.sendMessage("<e>Undid latest Grand Architect use of <a>{} <e>blocks!", blocks);
    }

    private static List<BuildingBlocks.Change> connectedFaces(SkyBlockPlayer player, BlockVec origin, BlockFace face) {
        Instance instance = player.getInstance();
        Block clicked = instance.getBlock(origin);
        List<BuildingBlocks.Change> faces = new ArrayList<>();
        Set<BlockVec> seen = new HashSet<>(Set.of(origin));
        Queue<BlockVec> queue = new ArrayDeque<>(List.of(origin));
        while (!queue.isEmpty() && faces.size() < MAX_COUNTED_BLOCKS) {
            BlockVec position = queue.remove();
            Block block = instance.getBlock(position);
            BlockVec target = position.relative(face);
            if (block.id() != clicked.id() || BuildingBlocks.itemOf(block) == null || !BuildingBlocks.canEdit(player, target)
                    || !instance.getBlock(target).air()) continue;
            faces.add(new BuildingBlocks.Change(target, BuildingBlocks.copyOf(block)));

            for (int first = -1; first <= 1; first++) {
                for (int second = -1; second <= 1; second++) {
                    BlockVec next = switch (face) {
                        case NORTH, SOUTH -> position.add(first, second, 0);
                        case EAST, WEST -> position.add(0, first, second);
                        case TOP, BOTTOM -> position.add(first, 0, second);
                    };
                    if (instance.isChunkLoaded(next) && seen.add(next)) queue.add(next);
                }
            }
        }
        return faces;
    }

    public static boolean canStore(SkyBlockItem item) {
        ItemType type = item.getItemType();
        if (type == null || item.getMaterial().block() == null) return false;
        return type == BuildingBlocks.itemOf(item.getMaterial().block());
    }

    private static int stored(SkyBlockItem wand, ItemType type) {
        return storage(wand).stream().filter(item -> item.getItemType() == type).mapToInt(SkyBlockItem::getAmount).sum();
    }

    private static void takeStored(SkyBlockItem wand, ItemType type, int amount) {
        List<SkyBlockItem> storage = storage(wand);
        int left = amount;
        for (SkyBlockItem item : storage) {
            if (item.getItemType() != type) continue;
            int taken = Math.min(left, item.getAmount());
            item.setAmount(item.getAmount() - taken);
            left -= taken;
        }
        storage.removeIf(item -> item.getAmount() == 0);
        store(wand, storage);
    }

    public static List<SkyBlockItem> storage(SkyBlockItem wand) {
        List<SkyBlockItem> storage = new ArrayList<>();
        for (UnderstandableSkyBlockItem item : wand.getAttributeHandler().getStoredItems()) {
            storage.add(new SkyBlockItem(item));
        }
        return storage;
    }

    public static void store(SkyBlockItem wand, List<SkyBlockItem> storage) {
        List<UnderstandableSkyBlockItem> items = wand.getAttributeHandler().getStoredItems();
        items.clear();
        storage.forEach(item -> items.add(item.toUnderstandable()));
    }
}
