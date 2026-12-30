package net.swofty.type.skyblockgeneric.farming;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** The crops of the Garden and of Jacob's Farming Contests. The names are the ids used in profiles and configurations. */
@Getter
public enum FarmingCrop {
    WHEAT("Wheat", ItemStatistic.WHEAT_FORTUNE, 1_000, EnchantmentType.TURBO_WHEAT, ItemType.WHEAT),
    CARROT("Carrot", ItemStatistic.CARROT_FORTUNE, 3_000, EnchantmentType.TURBO_CARROT, ItemType.CARROT),
    POTATO("Potato", ItemStatistic.POTATO_FORTUNE, 3_000, EnchantmentType.TURBO_POTATO, ItemType.POTATO),
    PUMPKIN("Pumpkin", ItemStatistic.PUMPKIN_FORTUNE, 1_000, EnchantmentType.TURBO_PUMPKIN, ItemType.PUMPKIN),
    SUGAR_CANE("Sugar Cane", ItemStatistic.SUGAR_CANE_FORTUNE, 2_000, EnchantmentType.TURBO_CANE, ItemType.SUGAR_CANE),
    MELON_SLICE("Melon Slice", ItemStatistic.MELON_FORTUNE, 5_000, EnchantmentType.TURBO_MELON, ItemType.MELON_SLICE),
    CACTUS("Cactus", ItemStatistic.CACTUS_FORTUNE, 2_000, EnchantmentType.TURBO_CACTUS, ItemType.CACTUS, ItemType.CACTUS_GREEN),
    COCOA_BEANS("Cocoa Beans", ItemStatistic.COCOA_BEANS_FORTUNE, 3_000, EnchantmentType.TURBO_COCO, ItemType.COCOA_BEANS),
    MUSHROOM("Mushroom", ItemStatistic.MUSHROOM_FORTUNE, 1_000, EnchantmentType.TURBO_MUSHROOMS,
            ItemType.RED_MUSHROOM, ItemType.BROWN_MUSHROOM),
    NETHER_WART("Nether Wart", ItemStatistic.NETHER_WART_FORTUNE, 3_000, EnchantmentType.TURBO_WARTS, ItemType.NETHER_WART),
    SUNFLOWER("Sunflower", ItemStatistic.SUNFLOWER_FORTUNE, 2_000, EnchantmentType.TURBO_SUNFLOWER, ItemType.SUNFLOWER),
    MOONFLOWER("Moonflower", ItemStatistic.MOONFLOWER_FORTUNE, 2_000, EnchantmentType.TURBO_MOONFLOWER, ItemType.MOONFLOWER),
    WILD_ROSE("Wild Rose", ItemStatistic.WILD_ROSE_FORTUNE, 2_000, EnchantmentType.TURBO_ROSE, ItemType.WILD_ROSE);

    private final String displayName;
    private final ItemStatistic fortune;
    /** What a personal best needs for every 0.1 fortune of Anita's Personal Bests perk. */
    private final int personalBestStep;
    private final EnchantmentType turboEnchantment;
    private final List<ItemType> items;

    FarmingCrop(String displayName, ItemStatistic fortune, int personalBestStep, EnchantmentType turboEnchantment, ItemType... items) {
        this.displayName = displayName;
        this.fortune = fortune;
        this.personalBestStep = personalBestStep;
        this.turboEnchantment = turboEnchantment;
        this.items = List.of(items);
    }

    public static @Nullable FarmingCrop of(@Nullable ItemType item) {
        return Arrays.stream(values()).filter(crop -> crop.items.contains(item)).findFirst().orElse(null);
    }

    public static @Nullable FarmingCrop byId(String id) {
        return Arrays.stream(values()).filter(crop -> crop.name().equalsIgnoreCase(id)).findFirst().orElse(null);
    }
}
