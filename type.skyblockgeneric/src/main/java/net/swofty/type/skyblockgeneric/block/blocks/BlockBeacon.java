package net.swofty.type.skyblockgeneric.block.blocks;

import net.minestom.server.item.ItemStack;
import lombok.NonNull;
import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.tag.Tag;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import net.swofty.type.skyblockgeneric.beacon.IslandBeacons;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.BlockBreakable;
import net.swofty.type.skyblockgeneric.block.impl.BlockInteractable;
import net.swofty.type.skyblockgeneric.block.impl.BlockPlaceable;
import net.swofty.type.skyblockgeneric.block.impl.CustomSkyBlockBlock;
import net.swofty.type.skyblockgeneric.furniture.FurnitureLimitPool;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIBeacon;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The one beacon of a private island. Breaking it loses the fuel that is left. */
public class BlockBeacon implements CustomSkyBlockBlock, BlockPlaceable, BlockBreakable, BlockInteractable {
    private static final Tag<Integer> TIER_TAG = Tag.Integer("beacon_tier");
    private static final String ITEM_PREFIX = "BEACON_";

    @Override
    public @NonNull Block getDisplayMaterial() {
        return Block.BEACON;
    }

    @Override
    public @NonNull Boolean shouldPlace(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    @Override
    public @NonNull Boolean shouldDestroy(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    @Override
    public void onPlace(PlayerBlockPlaceEvent event, SkyBlockBlock block) {
        if (event.isCancelled()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        ItemStack held = player.getItemInMainHand();
        SkyBlockItem item = new SkyBlockItem(held);
        event.setCancelled(true);
        if (!HypixelConst.isIslandServer()
                || !item.getComponent(ItemRequirementsComponent.class).ensureCanUse(player)
                || !player.getSkyBlockIsland().getFurnitureManager()
                .place(player, FurnitureLimitPool.BEACON, item.getDisplayName())) {
            return;
        }
        int tier = Integer.parseInt(item.getAttributeHandler().getTypeAsString().substring(ITEM_PREFIX.length()));
        event.getInstance().setBlock(event.getBlockPosition(), block.toBlock().withTag(TIER_TAG, tier));
        player.setItemInMainHand(held.withAmount(held.amount() - 1));
        IslandBeacons.save(player, IslandBeacon.placed(tier));
    }

    @Override
    public void onBreak(PlayerBlockBreakEvent event, SkyBlockBlock block) {
        if (event.isCancelled()) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        SkyBlockItem item = new SkyBlockItem(ItemType.valueOf(ITEM_PREFIX + event.getBlock().getTag(TIER_TAG)));
        event.setResultBlock(Block.AIR);
        IslandBeacons.save(player, IslandBeacon.NONE);
        player.getSkyBlockIsland().getFurnitureManager().remove(player, FurnitureLimitPool.BEACON, item.getDisplayName());
        player.addAndUpdateItem(item);
    }

    @Override
    public void onInteract(PlayerBlockInteractEvent event, SkyBlockBlock block) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (!HypixelConst.isIslandServer() || player.isGuest()) return;
        event.setBlockingItemUse(true);
        player.openView(new GUIBeacon());
    }
}
