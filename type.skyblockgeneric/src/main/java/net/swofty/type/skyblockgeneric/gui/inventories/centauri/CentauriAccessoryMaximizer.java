package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryCatalog;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CentauriAccessoryMaximizer {

    /** Fills the bag with the best accessory of every family. Those that are replaced go to the inventory or the stash. */
    public static void maximize(SkyBlockPlayer player) {
        AccessoryBagService.unlockAllSlots(player);
        player.getAccessoryPowers().setMetMaxwell(true);

        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        Map<String, Integer> slots = slotsByFamily(bag);
        boolean stashed = false;
        int kept = 0;
        for (ItemType best : AccessoryCatalog.best()) {
            AccessoryRegistry.Tier tier = AccessoryRegistry.tierOf(best);
            Integer slot = slots.get(tier.family());
            if (slot == null) {
                bag.add(perfect(new SkyBlockItem(best)));
            } else {
                SkyBlockItem current = bag.getInSlot(slot);
                if (AccessoryRegistry.tierOf(current.getAttributeHandler().getPotentialType()).tier() >= tier.tier()) {
                    perfect(current);
                    continue;
                }
                if (player.hasEmptySlots(1)) {
                    player.addAndUpdateItem(current);
                } else if (player.getStash().addToItemStash(current)) {
                    stashed = true;
                } else {
                    kept++;
                    continue;
                }
                bag.setInSlot(slot, perfect(new SkyBlockItem(best)));
            }
            bag.addDiscoveredAccessory(best);
        }
        AccessoryBagService.saveAll(player);

        if (stashed) player.sendStashNotification("item");
        if (kept > 0) player.sendMessage("<c>{} accessories were not replaced because your inventory and stash are full!", kept);
    }

    private static Map<String, Integer> slotsByFamily(DatapointAccessoryBag.PlayerAccessoryBag bag) {
        Set<SkyBlockItem> effective = Collections.newSetFromMap(new IdentityHashMap<>());
        effective.addAll(bag.getUniqueAccessories());
        Map<String, Integer> slots = new HashMap<>();
        bag.getAccessoryMap().forEach((slot, accessory) -> {
            if (!effective.contains(accessory)) return;
            slots.put(AccessoryRegistry.tierOf(accessory.getAttributeHandler().getPotentialType()).family(), slot);
        });
        return slots;
    }

    private static SkyBlockItem perfect(SkyBlockItem accessory) {
        Rarity rarity = accessory.getAttributeHandler().getRarity();
        if (rarity.isCanReforge() && AnvilCombineRegistry.canRecombobulate(accessory)
                && AccessoryPower.of(rarity.upgrade()) > AccessoryPower.of(rarity)) {
            accessory.getAttributeHandler().setRecombobulated(true);
        }
        if (ItemModifier.appliedOf(accessory, ItemModifier.Group.ENRICHMENT) == null
                && ItemModifier.STRENGTH_ENRICHMENT.canApplyTo(accessory)) {
            ItemModifier.STRENGTH_ENRICHMENT.applyTo(accessory);
        }
        return accessory;
    }
}
