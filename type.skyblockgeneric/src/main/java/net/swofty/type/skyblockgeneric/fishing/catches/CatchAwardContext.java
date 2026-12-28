package net.swofty.type.skyblockgeneric.fishing.catches;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.generic.event.HypixelEventHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCollection;
import net.swofty.type.skyblockgeneric.event.custom.CollectionUpdateEvent;
import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.PersonalAutomation;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

/**
 * Side-effect surface a {@link CatchPayload} sees when it's applied.
 * Keeps the payload variants free of FishingHook coupling while still
 * giving them everything they need (player, the rod that pulled them
 * up, and the bobber position for spawn placement).
 */
public record CatchAwardContext(SkyBlockPlayer player, SkyBlockItem rod, Pos hookPosition) {

    /** Counts towards the collection and lands in the sacks, the inventory or the stash, in that order. */
    void give(ItemType type, int amount) {
        if (player.canInsertItemIntoSacks(type, amount)) {
            player.getSackItems().increase(type, amount);
        } else {
            int maxStackSize = type.material.maxStackSize();
            for (int remaining = amount; remaining > 0; remaining -= maxStackSize) {
                PersonalAutomation.receive(player, new SkyBlockItem(type, Math.min(remaining, maxStackSize)));
            }
        }

        int oldAmount = player.getCollection().get(type);
        player.getCollection().increase(type, amount);
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COLLECTION, DatapointCollection.class)
            .setValue(player.getCollection());
        HypixelEventHandler.callCustomEvent(new CollectionUpdateEvent(player, type, oldAmount));
    }
}
