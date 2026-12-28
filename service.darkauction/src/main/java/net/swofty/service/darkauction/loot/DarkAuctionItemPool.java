package net.swofty.service.darkauction.loot;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.service.darkauction.DarkAuctionState;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DarkAuctionItemPool {
    private final List<WeightedItem> items = new ArrayList<>();
    private static final double DARK_PURPLE_DYE_FIRST_ROLL = 0.0025; // 0.25% chance
    private static final Random random = new Random();

    public DarkAuctionItemPool() {
        // Accessories (weight 24)
        items.add(new WeightedItem(ItemType.WITHER_ARTIFACT, 24));
        items.add(new WeightedItem(ItemType.NETHER_ARTIFACT, 24));
        items.add(new WeightedItem(ItemType.HOCUS_POCUS_CIPHER, 24));

        // Special Items (weight 16)
        items.add(new WeightedItem(ItemType.HYPERION, 16));
        items.add(new WeightedItem(ItemType.MIDAS_SWORD, 16));

        items.add(new WeightedItem(ItemType.ENDER_ARTIFACT, 24));
        items.add(new WeightedItem(ItemType.MAGIC_8_BALL, 12));
        items.add(new WeightedItem(ItemType.HEGEMONY_ARTIFACT, 2));

        // Epic Pets (weight 16)
        items.add(new WeightedItem(ItemType.BEE_PET, 16));
        items.add(new WeightedItem(ItemType.PERFECT_AMBER_GEM, 16));

        items.add(new WeightedItem(ItemType.ECCENTRIC_PAINTING_BUNDLE, 8));
    }

    /**
     * Select an item and remove it from the pool (so it can't be selected again in same auction)
     */
    public ItemType selectAndRemove() {
        // First roll for Dark Purple Dye
        if (random.nextDouble() < DARK_PURPLE_DYE_FIRST_ROLL) {
            return ItemType.DARK_PURPLE_DYE;
        }

        // Weighted random selection
        double totalWeight = items.stream().mapToDouble(WeightedItem::weight).sum();
        double randomValue = random.nextDouble() * totalWeight;
        double cumulative = 0;

        for (int i = 0; i < items.size(); i++) {
            cumulative += items.get(i).weight();
            if (randomValue < cumulative) {
                return items.remove(i).type();
            }
        }

        // If pool is exhausted, return Midas Sword
        return ItemType.MIDAS_SWORD;
    }

    public static long getStartingBid(String item) {
        return switch (item == null ? null : ItemType.get(item)) {
            case WITHER_ARTIFACT, NETHER_ARTIFACT -> 10_000_000;
            case ENDER_ARTIFACT, MAGIC_8_BALL -> 20_000_000;
            case HEGEMONY_ARTIFACT -> 100_000_000;
            case null, default -> DarkAuctionState.STARTING_BID;
        };
    }

    /**
     * Peek at what items are still available without removing
     */
    public List<ItemType> getAvailableItems() {
        return items.stream().map(WeightedItem::type).toList();
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public record WeightedItem(ItemType type, double weight) {}
}
