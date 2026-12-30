package net.swofty.type.garden.farming;

import lombok.Getter;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.farming.FarmingCrop;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

/** How a crop is planted and grows. The growth chances are those of Vanilla on wet farmland, per random tick. */
@Getter
public enum GardenCrop {
    WHEAT(FarmingCrop.WHEAT, ItemType.SEEDS, Kind.AGED, Block.WHEAT, 7, 1D / 3, Soils.FARMLAND),
    CARROT(FarmingCrop.CARROT, ItemType.CARROT, Kind.AGED, Block.CARROTS, 7, 1D / 3, Soils.FARMLAND),
    POTATO(FarmingCrop.POTATO, ItemType.POTATO, Kind.AGED, Block.POTATOES, 7, 1D / 3, Soils.FARMLAND),
    PUMPKIN(FarmingCrop.PUMPKIN, ItemType.PUMPKIN_SEEDS, Kind.STEM, Block.PUMPKIN_STEM, 7, 1D / 3, Soils.FARMLAND),
    MELON(FarmingCrop.MELON_SLICE, ItemType.MELON_SEEDS, Kind.STEM, Block.MELON_STEM, 7, 1D / 3, Soils.FARMLAND),
    NETHER_WART(FarmingCrop.NETHER_WART, ItemType.NETHER_WART, Kind.AGED, Block.NETHER_WART, 3, 1D / 10, List.of(Block.SOUL_SAND)),
    COCOA_BEANS(FarmingCrop.COCOA_BEANS, ItemType.COCOA_BEANS, Kind.AGED, Block.COCOA, 2, 1D / 5,
            List.of(Block.JUNGLE_LOG, Block.JUNGLE_WOOD, Block.STRIPPED_JUNGLE_LOG, Block.STRIPPED_JUNGLE_WOOD)),
    SUGAR_CANE(FarmingCrop.SUGAR_CANE, ItemType.SUGAR_CANE, Kind.COLUMN, Block.SUGAR_CANE, 0, 1D / 16, Soils.CANE),
    CACTUS(FarmingCrop.CACTUS, ItemType.CACTUS, Kind.COLUMN, Block.CACTUS, 0, 1D / 16, Soils.SAND),
    RED_MUSHROOM(FarmingCrop.MUSHROOM, ItemType.RED_MUSHROOM, Kind.SPREADING, Block.RED_MUSHROOM, 0, 1D / 25, Soils.MUSHROOM),
    BROWN_MUSHROOM(FarmingCrop.MUSHROOM, ItemType.BROWN_MUSHROOM, Kind.SPREADING, Block.BROWN_MUSHROOM, 0, 1D / 25, Soils.MUSHROOM),
    /** Harvested at night it gives Moonflowers. */
    SUNFLOWER(FarmingCrop.SUNFLOWER, ItemType.SUNFLOWER, Kind.FLOWER, Block.SUNFLOWER, 0, 1D / 16, Soils.FLOWER),
    WILD_ROSE(FarmingCrop.WILD_ROSE, ItemType.WILD_ROSE, Kind.FLOWER, Block.ROSE_BUSH, 0, 1D / 16, Soils.FLOWER);

    enum Kind {
        /** Ripens in place. */
        AGED,
        /** Ripens and then bears fruit next to it again and again. */
        STEM,
        /** Grows up to three blocks high. */
        COLUMN,
        /** Spreads onto free soil next to it. */
        SPREADING,
        /** Young plants only show the lower half. */
        FLOWER
    }

    private static final class Soils {
        private static final List<Block> FARMLAND = List.of(Block.FARMLAND);
        private static final List<Block> SAND = List.of(Block.SAND, Block.RED_SAND);
        private static final List<Block> CANE = List.of(Block.GRASS_BLOCK, Block.DIRT, Block.COARSE_DIRT, Block.PODZOL,
                Block.SAND, Block.RED_SAND, Block.MYCELIUM);
        private static final List<Block> MUSHROOM = List.of(Block.MYCELIUM, Block.PODZOL);
        private static final List<Block> FLOWER = List.of(Block.FARMLAND, Block.GRASS_BLOCK, Block.DIRT);
    }

    private final FarmingCrop crop;
    private final ItemType seed;
    private final Kind kind;
    private final Block block;
    private final int maximumAge;
    private final double growthChance;
    private final List<Block> soils;

    GardenCrop(FarmingCrop crop, ItemType seed, Kind kind, Block block, int maximumAge, double growthChance, List<Block> soils) {
        this.crop = crop;
        this.seed = seed;
        this.kind = kind;
        this.block = block;
        this.maximumAge = maximumAge;
        this.growthChance = growthChance;
        this.soils = soils;
    }

    public static @Nullable GardenCrop bySeed(@Nullable ItemType seed) {
        if (seed == ItemType.MOONFLOWER) return SUNFLOWER;
        return Arrays.stream(values()).filter(crop -> crop.seed == seed).findFirst().orElse(null);
    }

    public static @Nullable GardenCrop byBlock(Block block) {
        return Arrays.stream(values()).filter(crop -> crop.block.compare(block)).findFirst().orElse(null);
    }

    boolean growsOn(Block soil) {
        return soils.stream().anyMatch(soil::compare);
    }

    boolean isRipe(Block block) {
        return kind == Kind.AGED && age(block) >= maximumAge;
    }

    static int age(Block block) {
        String age = block.getProperty("age");
        return age == null ? 0 : Integer.parseInt(age);
    }

    @Nullable Block fruit() {
        return switch (this) {
            case PUMPKIN -> Block.PUMPKIN;
            case MELON -> Block.MELON;
            default -> null;
        };
    }
}
