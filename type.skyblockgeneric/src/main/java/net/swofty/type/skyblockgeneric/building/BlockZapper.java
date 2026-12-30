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
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

/** The Block Zapper: moves connected blocks of one type, placed by players, back into the inventory. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlockZapper {
    private static final int MAX_BLOCKS = 164;
    private static final Tag<BuildingBlocks.Undo> UNDO = Tag.Transient("block_zapper_undo");

    public static boolean zap(SkyBlockPlayer player, Point origin) {
        if (!BuildingBlocks.isBuildingWorld(player)) {
            player.sendMessage("<c>You cannot use this item on a public island!");
            return false;
        }
        if (!BuildingBlocks.canEdit(player, origin)) return false;
        Instance instance = player.getInstance();
        Block clicked = instance.getBlock(origin);
        ItemType type = BuildingBlocks.itemOf(clicked);
        if (type == null || BuildingBlocks.isBelowCrop(instance, origin)) {
            player.sendMessage("<c>Can't zap this!");
            return false;
        }
        if (!BuildingBlocks.isPlayerPlaced(clicked)) {
            player.sendMessage("<c>You can only zap blocks you've placed!");
            return false;
        }

        List<BuildingBlocks.Change> zapped = connectedBlocks(player, origin.asBlockVec());
        int items = zapped.stream().mapToInt(change -> BuildingBlocks.itemsPerBlock(change.block())).sum();
        if (!player.canFitItem(PlayerItemUpdater.playerUpdate(player, new SkyBlockItem(type).getItemStack(), true)
                .amount(items).build())) {
            player.sendMessage("<c>You don't have enough room in your inventory to hold all the zapped blocks!");
            return false;
        }

        zapped.forEach(change -> instance.setBlock(change.position(), Block.AIR));
        BuildingBlocks.give(player, type, items);
        player.setTag(UNDO, new BuildingBlocks.Undo(instance, type, zapped));
        player.sendMessage("<e>Zapped <a>{} <e>blocks! <click:run:'/undozap'><a><l>UNDO</click>", zapped.size());
        return true;
    }

    /** Puts the zapped blocks back, as far as the player still carries them and their places are free. */
    public static void undo(SkyBlockPlayer player) {
        BuildingBlocks.Undo undo = BuildingBlocks.Undo.take(player, UNDO);
        if (undo == null) {
            player.sendMessage("<c>The undo on this zap has expired!");
            return;
        }
        int carried = player.countItem(undo.type());
        int spent = 0;
        List<BuildingBlocks.Change> restored = new ArrayList<>();
        for (BuildingBlocks.Change change : undo.changes()) {
            int cost = BuildingBlocks.itemsPerBlock(change.block());
            if (spent + cost > carried || !BuildingBlocks.canEdit(player, change.position())
                    || !undo.instance().getBlock(change.position()).air()) continue;
            spent += cost;
            restored.add(change);
        }
        if (spent > 0) player.takeItem(undo.type(), spent);
        restored.forEach(change -> undo.instance().setBlock(change.position(), change.block()));
        player.sendMessage("<e>Unzapped <a>{} <e>blocks!", restored.size());
    }

    private static List<BuildingBlocks.Change> connectedBlocks(SkyBlockPlayer player, BlockVec origin) {
        Instance instance = player.getInstance();
        Block clicked = instance.getBlock(origin);
        List<BuildingBlocks.Change> connected = new ArrayList<>();
        Set<BlockVec> seen = new HashSet<>(Set.of(origin));
        Queue<BlockVec> queue = new ArrayDeque<>(List.of(origin));
        while (!queue.isEmpty() && connected.size() < MAX_BLOCKS) {
            BlockVec position = queue.remove();
            if (!BuildingBlocks.canEdit(player, position)) continue;
            Block block = instance.getBlock(position);
            if (block.id() != clicked.id() || BuildingBlocks.itemOf(block) == null || !BuildingBlocks.isPlayerPlaced(block)
                    || BuildingBlocks.isBelowCrop(instance, position)) continue;
            connected.add(new BuildingBlocks.Change(position, block));
            for (BlockFace side : BlockFace.values()) {
                BlockVec next = position.relative(side);
                if (seen.add(next)) queue.add(next);
            }
        }
        return connected;
    }
}
