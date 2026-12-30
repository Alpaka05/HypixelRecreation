package net.swofty.type.skyblockgeneric.block.blocks;

import lombok.NonNull;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.instance.block.Block;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.BlockInteractable;
import net.swofty.type.skyblockgeneric.block.impl.CustomSkyBlockBlock;
import net.swofty.type.skyblockgeneric.building.IslandPortals;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIRemovePortal;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** The inside of a portal on a private island. Clicking it offers to remove the portal. */
public class BlockTravelPortal implements CustomSkyBlockBlock, BlockInteractable {
    @Override
    public @NonNull Block getDisplayMaterial() {
        return Block.NETHER_PORTAL;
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
    public void onInteract(PlayerBlockInteractEvent event, SkyBlockBlock block) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        if (!HypixelConst.isIslandServer() || player.isGuest() || !IslandPortals.isPortal(event.getBlock())) return;
        event.setBlockingItemUse(true);
        new GUIRemovePortal(IslandPortals.idOf(event.getBlock())).open(player);
    }
}
