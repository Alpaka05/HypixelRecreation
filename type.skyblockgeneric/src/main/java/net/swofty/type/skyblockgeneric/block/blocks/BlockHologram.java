package net.swofty.type.skyblockgeneric.block.blocks;

import lombok.NonNull;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.event.entity.EntityAttackEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.event.player.PlayerEntityInteractEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.CustomSkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.EntityBackedBlock;
import net.swofty.type.skyblockgeneric.building.BuildingBlocks;
import net.swofty.type.skyblockgeneric.furniture.FurnitureLimitPool;
import net.swofty.type.skyblockgeneric.furniture.FurniturePlacement;
import net.swofty.type.skyblockgeneric.furniture.HologramFurniture;
import net.swofty.type.skyblockgeneric.furniture.IslandFurnitureManager;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIHologram;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.UUID;

/** The Hologram furniture. It consists of entities only, the block itself stays empty. */
public final class BlockHologram implements CustomSkyBlockBlock, EntityBackedBlock {
    @Override
    public @NonNull Block getDisplayMaterial() {
        return Block.AIR;
    }

    @Override
    public @NonNull Boolean shouldPlace(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    @Override
    public @NonNull Boolean shouldDestroy(SkyBlockPlayer player) {
        return HypixelConst.isIslandServer();
    }

    public static void place(PlayerBlockPlaceEvent event, SkyBlockPlayer player, SkyBlockItem item) {
        event.setCancelled(true);
        BlockVec block = event.getBlockPosition().asBlockVec();
        if (!HypixelConst.isIslandServer() || !BuildingBlocks.canEdit(player, block)) return;
        IslandFurnitureManager manager = player.getSkyBlockIsland().getFurnitureManager();
        if (manager.findPlacementAt(block.x(), block.y(), block.z()) != null
                || !manager.place(player, FurnitureLimitPool.FURNITURE, item.getDisplayName())) return;

        Pos position = HologramFurniture.position(block.x(), block.y(), block.z());
        ItemStack held = player.getItemInMainHand();
        player.setItemInMainHand(held.withAmount(held.amount() - 1));
        manager.register(new FurniturePlacement(UUID.randomUUID(), HologramFurniture.NAME, FurnitureLimitPool.FURNITURE,
                item.getDisplayName(), block.x(), block.y(), block.z(), position.x(), position.y(), position.z(),
                "HOLOGRAM"), event.getInstance());
    }

    @Override
    public void onEntityInteract(PlayerEntityInteractEvent event, SkyBlockBlock block, String blockId) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        UUID placement = UUID.fromString(blockId);
        if (HypixelConst.isIslandServer() && player.getSkyBlockIsland().getFurnitureManager().hasPlacement(placement)) {
            new GUIHologram(placement).open(player);
        }
    }

    @Override
    public void onEntityAttack(EntityAttackEvent event, SkyBlockBlock block, String blockId) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getEntity();
        if (HypixelConst.isIslandServer() && player.getSkyBlockIsland().getFurnitureManager()
                .remove(player, UUID.fromString(blockId))) {
            player.addAndUpdateItem(ItemType.HOLOGRAM);
        }
    }
}
