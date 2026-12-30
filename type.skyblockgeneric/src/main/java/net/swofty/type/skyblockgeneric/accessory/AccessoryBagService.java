package net.swofty.type.skyblockgeneric.accessory;

import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minestom.server.item.ItemStack;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHunting;
import net.swofty.type.skyblockgeneric.hunting.AttributeEffectService;
import net.swofty.type.skyblockgeneric.hunting.AttributeId;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.NewAccessoryLevelCause;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AccessoryBagService {
    public static final int MAX_JACOBUS_UPGRADES = 99;
    public static final int SLOTS_PER_UPGRADE = 2;
    private static final int DEFAULT_SLOTS = 18;
    private static final int SLOTS_PER_COLLECTION_TIER = 6;
    private static final int REDSTONE_MINER_SLOTS = 4;
    private static final AttributeId ACCESSORY_SIZE_ATTRIBUTE = AttributeId.parse("R34");
    private static final List<CustomCollectionAward> COLLECTION_UPGRADES = List.of(
            CustomCollectionAward.ACCESSORY_BAG, CustomCollectionAward.ACCESSORY_BAG_UPGRADE_1,
            CustomCollectionAward.ACCESSORY_BAG_UPGRADE_2, CustomCollectionAward.ACCESSORY_BAG_UPGRADE_3,
            CustomCollectionAward.ACCESSORY_BAG_UPGRADE_4, CustomCollectionAward.ACCESSORY_BAG_UPGRADE_5,
            CustomCollectionAward.ACCESSORY_BAG_UPGRADE_6, CustomCollectionAward.ACCESSORY_BAG_UPGRADE_7);

    public enum PlaceResult {
        PLACED,
        NOT_AN_ACCESSORY,
        BAG_FULL,
        BETTER_ONE_IN_BAG
    }

    public static int totalSlots(SkyBlockPlayer player) {
        DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
        return DEFAULT_SLOTS + collectionSlots(player)
                + powers.getJacobusUpgrades() * SLOTS_PER_UPGRADE
                + CommunityUpgrades.getLevel(player, CommunityUpgrade.ACCESSORY_BAG) * SLOTS_PER_UPGRADE
                + (powers.isRedstoneMinerQuest() ? REDSTONE_MINER_SLOTS : 0)
                + attributeSlots(player.getHuntingData());
    }

    public static boolean hasFreeSlot(SkyBlockPlayer player) {
        return player.getAccessoryBag().getAccessoryMap().size() < totalSlots(player);
    }

    /** Grants every slot of the Redstone collection, Jacobus and Elizabeth. The caller has to save. */
    public static void unlockAllSlots(SkyBlockPlayer player) {
        for (CustomCollectionAward award : COLLECTION_UPGRADES) {
            Map.Entry<ItemType, Integer> requirement = CustomCollectionAward.AWARD_CACHE.get(award);
            if (requirement == null || player.hasCustomCollectionAward(award)) continue;
            player.getCollection().set(requirement.getKey(), requirement.getValue());
        }
        player.getAccessoryPowers().setJacobusUpgrades(MAX_JACOBUS_UPGRADES);
        CommunityUpgrades.complete(player, CommunityUpgrade.ACCESSORY_BAG);
    }

    private static int attributeSlots(DatapointHunting.HuntingData data) {
        return data.level(ACCESSORY_SIZE_ATTRIBUTE) == 0 ? 0
                : (int) AttributeEffectService.value(data, ACCESSORY_SIZE_ATTRIBUTE);
    }

    public static int collectionSlots(SkyBlockPlayer player) {
        return (int) COLLECTION_UPGRADES.stream().filter(player::hasCustomCollectionAward).count()
                * SLOTS_PER_COLLECTION_TIER;
    }

    /** The price of the next {@value #SLOTS_PER_UPGRADE} slots at Jacobus. */
    public static long jacobusCost(int boughtUpgrades) {
        return switch (boughtUpgrades) {
            case 0 -> 100_000;
            case 1 -> 250_000;
            case 2 -> 500_000;
            default -> Math.min(10_000_000, (boughtUpgrades - 1) * 500_000L);
        };
    }

    /** Moves one accessory from the inventory into the bag, where it replaces a lower tier of its family. */
    public static PlaceResult placeFromInventory(SkyBlockPlayer player, int inventorySlot) {
        return placeFromInventory(player, inventorySlot, totalSlots(player));
    }

    static PlaceResult placeFromInventory(SkyBlockPlayer player, int inventorySlot, int totalSlots) {
        ItemStack stack = player.getInventory().getItemStack(inventorySlot);
        SkyBlockItem accessory = new SkyBlockItem(stack);
        if (!AccessoryPower.isAccessory(accessory)) return PlaceResult.NOT_AN_ACCESSORY;
        accessory.setAmount(1);

        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        ItemType type = accessory.getAttributeHandler().getPotentialType();
        List<SkyBlockItem> effective = bag.getUniqueAccessories();
        Optional<Map.Entry<Integer, SkyBlockItem>> current = bag.getAccessoryMap().entrySet().stream()
                .filter(entry -> effective.contains(entry.getValue()))
                .filter(entry -> familyOf(entry.getValue()).equals(AccessoryRegistry.tierOf(type).family()))
                .findFirst();

        if (current.isPresent()) {
            if (!AccessoryPower.canReplace(accessory, current.get().getValue())) return PlaceResult.BETTER_ONE_IN_BAG;
            bag.setInSlot(current.get().getKey(), accessory);
        } else {
            if (bag.getAccessoryMap().size() >= totalSlots) return PlaceResult.BAG_FULL;
            bag.add(accessory);
        }
        player.getInventory().setItemStack(inventorySlot, stack.consume(1));
        current.ifPresent(replaced -> player.addAndUpdateItem(replaced.getValue()));

        bag.addDiscoveredAccessory(type);
        NewAccessoryLevelCause cause = SkyBlockLevelCause.getAccessoryCause(type);
        if (cause != null) player.getSkyBlockExperience().addExperience(cause);
        save(player);
        return PlaceResult.PLACED;
    }

    /** @return false if the inventory has no room for the accessory */
    public static boolean takeOut(SkyBlockPlayer player, int bagSlot) {
        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        SkyBlockItem accessory = bag.getInSlot(bagSlot);
        if (accessory == null) return true;
        if (!player.canFitItem(accessory.getItemStack())) return false;
        bag.removeFromSlot(bagSlot);
        player.addAndUpdateItem(accessory);
        save(player);
        return true;
    }

    /** @param bagSlot null for the accessory in the main hand */
    public static SkyBlockItem configurable(SkyBlockPlayer player, @Nullable Integer bagSlot) {
        if (bagSlot == null) return new SkyBlockItem(player.getItemInMainHand());
        SkyBlockItem accessory = player.getAccessoryBag().getInSlot(bagSlot);
        return accessory == null ? new SkyBlockItem(ItemStack.AIR) : accessory;
    }

    /** Stores what was changed on the accessory from {@link #configurable}. */
    public static void saveConfigurable(SkyBlockPlayer player, @Nullable Integer bagSlot, SkyBlockItem accessory) {
        if (bagSlot == null) {
            player.setItemInHand(accessory);
            player.getStatistics().updateAccessoryStatistics();
        } else {
            save(player);
        }
    }

    public static void learn(SkyBlockPlayer player, BagPower power) {
        player.getAccessoryPowers().getLearned().add(power);
        player.getAccessoryPowers().setSelected(power);
        savePowers(player);
    }

    public static void savePowers(SkyBlockPlayer player) {
        storePowers(player);
        player.getStatistics().updateAccessoryStatistics();
    }

    /** Saves the bag and its powers with a single recalculation of the statistics. */
    public static void saveAll(SkyBlockPlayer player) {
        storePowers(player);
        save(player);
    }

    private static void storePowers(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_POWERS, DatapointAccessoryPowers.class)
                .setValue(player.getAccessoryPowers());
    }

    private static void save(SkyBlockPlayer player) {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_BAG, DatapointAccessoryBag.class)
                .setValue(player.getAccessoryBag());
        player.getStatistics().updateAccessoryStatistics();
    }

    private static String familyOf(SkyBlockItem accessory) {
        return AccessoryRegistry.tierOf(accessory.getAttributeHandler().getPotentialType()).family();
    }
}
