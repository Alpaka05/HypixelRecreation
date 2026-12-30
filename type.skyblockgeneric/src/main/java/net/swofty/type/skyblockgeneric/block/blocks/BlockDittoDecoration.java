package net.swofty.type.skyblockgeneric.block.blocks;

import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.tag.Tag;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.building.BuildingBlocks;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/** A decoration that remembers which head it was copied from. */
public class BlockDittoDecoration extends BlockDecoration {
    private static final Tag<String> HEAD_TAG = Tag.String("ditto_head");

    @Override
    public void onPlace(PlayerBlockPlaceEvent event, SkyBlockBlock block) {
        if (!BuildingBlocks.canEdit((SkyBlockPlayer) event.getPlayer(), event.getBlockPosition())) {
            event.setCancelled(true);
            return;
        }
        super.onPlace(event, block);
    }

    @Override
    protected Block writeItem(Block block, SkyBlockItem item) {
        return super.writeItem(block, item).withTag(HEAD_TAG, item.getAttributeHandler().getDittoHead());
    }

    @Override
    protected SkyBlockItem readItem(Block block, String type) {
        SkyBlockItem item = super.readItem(block, type);
        String head = block.getTag(HEAD_TAG);
        if (head != null) item.getAttributeHandler().setDittoHead(head);
        return item;
    }
}
