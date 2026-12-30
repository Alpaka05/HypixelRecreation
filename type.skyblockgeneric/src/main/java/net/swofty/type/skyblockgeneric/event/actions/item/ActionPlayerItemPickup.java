package net.swofty.type.skyblockgeneric.event.actions.item;

import net.minestom.server.event.item.PickupItemEvent;
import net.minestom.server.event.player.PlayerMoveEvent;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.entity.drop.ItemPickup;
import net.swofty.type.generic.event.EventNodes;
import net.swofty.type.generic.event.HypixelEventClass;
import net.swofty.type.generic.event.phase.EventPhase;
import net.swofty.type.generic.event.phase.PhasedEvent;
import net.swofty.type.skyblockgeneric.entity.DroppedItemEntityImpl;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.PersonalAutomation;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class ActionPlayerItemPickup implements HypixelEventClass {

    @PhasedEvent(node = EventNodes.PLAYER, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(PlayerMoveEvent event) {
        final SkyBlockPlayer player = (SkyBlockPlayer) event.getPlayer();

        var items = DroppedItemEntityImpl.getDroppedItems().get(player);
        if (items != null) {
            double reachMultiplier = player.getStatistics().getActiveAccessories().contains(ItemType.MAGNETIC_TALISMAN) ? 3 : 1;
            items.forEach(item -> {
                if (ItemPickup.isWithinRange(player, item, reachMultiplier)) collect(player, item);
            });
        }
    }

    /** Minestom picks items up by itself on every tick, but only removes them without giving them to anybody. */
    @PhasedEvent(node = EventNodes.ALL, requireDataLoaded = false, phase = EventPhase.GAMEPLAY)
    public void run(PickupItemEvent event) {
        event.setCancelled(true);
        if (event.getLivingEntity() instanceof SkyBlockPlayer player
                && event.getItemEntity() instanceof DroppedItemEntityImpl item && item.getPlayer() == player) {
            collect(player, item);
        }
    }

    private static void collect(SkyBlockPlayer player, DroppedItemEntityImpl item) {
        if (item.isRemoved() || !item.isPickable()) return;

        SkyBlockItem dropped = item.getItem();
        int amount = dropped.getAmount();

        ItemPickup.sendCollectPacket(player, item, amount);
        ItemPickup.playPickupSound(player);

        ItemType type = dropped.getAttributeHandler().getPotentialType();
        if (player.canInsertItemIntoSacks(type, amount)) {
            player.getSackItems().increase(type, amount);
        } else if (!player.putRuneIntoSack(dropped)) {
            PersonalAutomation.receive(player, dropped);
        }
        item.remove();
    }
}
