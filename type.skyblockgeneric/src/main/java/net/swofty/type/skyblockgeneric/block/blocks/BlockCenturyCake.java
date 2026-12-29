package net.swofty.type.skyblockgeneric.block.blocks;

import net.minestom.server.event.player.PlayerBlockBreakEvent;
import net.minestom.server.event.player.PlayerBlockInteractEvent;
import net.minestom.server.event.player.PlayerBlockPlaceEvent;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.skyblockgeneric.block.SkyBlockBlock;
import net.swofty.type.skyblockgeneric.block.impl.BlockInteractable;
import net.swofty.type.skyblockgeneric.furniture.FurnitureLimitPool;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryEffects;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import net.swofty.type.skyblockgeneric.potion.CenturyCake;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.concurrent.ThreadLocalRandom;

/** A Century Cake on a private island: everyone, guests too, may eat from it as often as they like. */
public class BlockCenturyCake extends BlockDecoration implements BlockInteractable {
    private static final double CAKE_SOUL_CHANCE = 0.001;

    @Override
    public void onPlace(PlayerBlockPlaceEvent event, SkyBlockBlock block) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        ItemStack held = player.getItemInMainHand();
        if (!player.getSkyBlockIsland().getFurnitureManager().place(player, FurnitureLimitPool.CENTURY_CAKE,
                new SkyBlockItem(held).getDisplayName())) {
            event.setCancelled(true);
            return;
        }
        super.onPlace(event, block);
    }

    @Override
    public void onBreak(PlayerBlockBreakEvent event, SkyBlockBlock block) {
        CenturyCake cake = CenturyCake.fromName(event.getBlock().getTag(ITEM_TYPE_TAG));
        super.onBreak(event, block);
        if (cake == null) return;
        SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();
        player.getSkyBlockIsland().getFurnitureManager().remove(player, FurnitureLimitPool.CENTURY_CAKE,
                new SkyBlockItem(ItemType.valueOf(cake.name())).getDisplayName());
    }

    @Override
    public void onInteract(PlayerBlockInteractEvent event, SkyBlockBlock block) {
        CenturyCake cake = CenturyCake.fromName(event.getBlock().getTag(ITEM_TYPE_TAG));
        if (cake == null || !HypixelConst.isIslandServer()) return;
        event.setBlockingItemUse(true);
        eat((SkyBlockPlayer) event.getPlayer(), cake);
    }

    public static boolean isCake(Block block) {
        return CenturyCake.fromName(block.getTag(ITEM_TYPE_TAG)) != null;
    }

    public static void eat(SkyBlockPlayer player, CenturyCake cake) {
        boolean refreshed = ActiveEffectService.stored(player).eat(cake, System.currentTimeMillis());
        ActiveEffectService.save(player);
        player.sendMessage("<d><l>{}! </l><e>You {} <stat:{}> +{} <e>for <a>48 <e>hours!",
                refreshed ? "Big Yum" : "Yum", refreshed ? "refresh" : "gain", cake.getStatistic().name(), cake.getAmount());
        if (!refreshed && ThreadLocalRandom.current().nextDouble() < CAKE_SOUL_CHANCE * AccessoryEffects.cakeSoulMultiplier(player)) {
            player.addAndUpdateItem(ItemType.CAKE_SOUL);
        }
    }
}
