package net.swofty.dungeons.catacombs.loot;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Reward chests of The Catacombs - Floor I. A chest has a quality budget: rewards are drawn by weight among
 * those still affordable until nothing fits, and what is left over turns into Undead Essence.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FloorOneLoot {
    public static final String WITHER_ESSENCE = "WITHER_ESSENCE";
    public static final String UNDEAD_ESSENCE = "UNDEAD_ESSENCE";
    private static final double S_PLUS_QUALITY = 1.05;

    public record Reward(String id, int amount, int addedCost) {}

    /** {@code weights} are indexed by chest: wood, gold, diamond, emerald, obsidian. */
    private record Entry(String id, int quality, int addedCost, int... weights) {}

    private static final int[] QUALITY = {110, 160, 200, 240, 300};
    private static final int[] GUARANTEED_UNDEAD = {3, 5, 8, 12, 15};
    private static final int[] GUARANTEED_WITHER = {4, 5, 6, 6, 6};

    private static final List<Entry> ENTRIES = List.of(
            new Entry("RECOMBOBULATOR_3000", 250, 5_000_000, 0, 0, 0, 0, 3),
            new Entry("BONZO_STAFF", 240, 2_000_000, 0, 0, 0, 1, 1),
            new Entry("FUMING_POTATO_BOOK", 220, 1_000_000, 0, 0, 0, 2, 2),
            new Entry("BONZO_MASK", 200, 1_000_000, 0, 0, 1, 2, 3),
            new Entry("RED_NOSE", 180, 0, 0, 0, 2, 3, 3),
            new Entry("BALLOON_SNAKE", 170, 0, 0, 0, 2, 2, 4),
            new Entry("HOT_POTATO_BOOK", 160, 0, 0, 5, 6, 7, 5),
            new Entry("ENCHANTMENT_COMBO_1", 120, 0, 0, 20, 20, 20, 15),
            new Entry("ENCHANTMENT_NO_PAIN_NO_GAIN_1", 120, 0, 0, 20, 20, 20, 15),
            new Entry("NECROMANCER_BROOCH", 110, 0, 1, 10, 12, 10, 10),
            new Entry("ENCHANTMENT_BANK_1", 100, 0, 20, 20, 10, 8, 2),
            new Entry("ENCHANTMENT_ULTIMATE_JERRY_1", 100, 0, 1, 1, 1, 1, 1),
            new Entry("ENCHANTMENT_REJUVENATE_1", 80, 0, 30, 45, 40, 30, 25),
            new Entry("ENCHANTMENT_FEATHER_FALLING_6", 80, 0, 40, 40, 30, 18, 8),
            new Entry("ENCHANTMENT_INFINITE_QUIVER_6", 80, 0, 40, 35, 30, 18, 8),
            new Entry(WITHER_ESSENCE, 10, 0, 1, 1, 1, 1, 1));

    public static List<Reward> roll(CatacombsRewardChest chest, boolean sPlus, RandomGenerator random) {
        return roll(chest, sPlus, 1, random);
    }

    public static List<Reward> roll(CatacombsRewardChest chest, boolean sPlus, double qualityMultiplier, RandomGenerator random) {
        int index = chest.ordinal();
        if (index >= QUALITY.length) throw new IllegalArgumentException(chest + " does not exist on Floor I");

        int quality = (int) Math.floor(QUALITY[index] * (sPlus ? S_PLUS_QUALITY : 1) * qualityMultiplier);
        int witherEssence = GUARANTEED_WITHER[index];
        List<Reward> rewards = new ArrayList<>();
        List<Entry> pool = new ArrayList<>(ENTRIES);
        while (true) {
            int budget = quality;
            pool.removeIf(entry -> entry.quality() > budget || entry.weights()[index] == 0);
            if (pool.isEmpty()) break;

            int roll = random.nextInt(pool.stream().mapToInt(entry -> entry.weights()[index]).sum());
            Entry picked = null;
            for (Entry entry : pool) {
                roll -= entry.weights()[index];
                if (roll < 0) {
                    picked = entry;
                    break;
                }
            }
            quality -= picked.quality();
            if (picked.id().equals(WITHER_ESSENCE)) {
                witherEssence++;
            } else {
                pool.remove(picked);
                rewards.add(new Reward(picked.id(), 1, picked.addedCost()));
            }
        }
        rewards.add(new Reward(UNDEAD_ESSENCE, GUARANTEED_UNDEAD[index] + quality, 0));
        rewards.add(new Reward(WITHER_ESSENCE, witherEssence, 0));
        return List.copyOf(rewards);
    }
}
