package net.swofty.type.skyblockgeneric.enchantment.impl;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentSource;
import net.swofty.type.skyblockgeneric.enchantment.abstr.PlayerStatisticEnchant;
import net.swofty.type.skyblockgeneric.farming.contest.ContestBracket;
import net.swofty.type.skyblockgeneric.farming.contest.JacobContests;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The fortune for a single crop. The two highest levels only work for players who did well in a contest for that crop. */
public abstract class EnchantmentTurbo extends StandardEnchantment implements PlayerStatisticEnchant {
    private static final int FORTUNE_PER_LEVEL = 5;

    private final String cropId;
    private final String cropName;

    protected EnchantmentTurbo(String cropId, String cropName) {
        super(1, new int[]{10, 20, 30, 40, 50}, List.of(EnchantItemGroups.HOE),
                new EnchantmentSource("Jacob's Farming Contest", 1, 1),
                new EnchantmentSource(EnchantmentSource.SourceType.BAZAAR, 1, 5));
        this.cropId = cropId;
        this.cropName = cropName;
    }

    @Override
    public String getDescription(int level) {
        ContestBracket required = requiredBracket(level);
        String description = "Grants <6>+" + level * FORTUNE_PER_LEVEL + " " + cropName + " Fortune<7>.";
        return required == null ? description
                : description + " Requires " + required.getColor() + required.name() + "</l> <7>in a " + cropName + " Contest!";
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, int level) {
        ContestBracket required = requiredBracket(level);
        if (required != null && !JacobContests.hasReached(player, cropId, required)) return ItemStatistics.empty();
        return base(ItemStatistic.valueOf(cropId.replace("MELON_SLICE", "MELON") + "_FORTUNE"), level * FORTUNE_PER_LEVEL);
    }

    private static @Nullable ContestBracket requiredBracket(int level) {
        return switch (level) {
            case 4 -> ContestBracket.BRONZE;
            case 5 -> ContestBracket.SILVER;
            default -> null;
        };
    }

    public static final class Wheat extends EnchantmentTurbo {
        public Wheat() {
            super("WHEAT", "Wheat");
        }
    }

    public static final class Carrot extends EnchantmentTurbo {
        public Carrot() {
            super("CARROT", "Carrot");
        }
    }

    public static final class Potato extends EnchantmentTurbo {
        public Potato() {
            super("POTATO", "Potato");
        }
    }

    public static final class Pumpkin extends EnchantmentTurbo {
        public Pumpkin() {
            super("PUMPKIN", "Pumpkin");
        }
    }

    public static final class Cane extends EnchantmentTurbo {
        public Cane() {
            super("SUGAR_CANE", "Sugar Cane");
        }
    }

    public static final class Melon extends EnchantmentTurbo {
        public Melon() {
            super("MELON_SLICE", "Melon Slice");
        }
    }

    public static final class Cactus extends EnchantmentTurbo {
        public Cactus() {
            super("CACTUS", "Cactus");
        }
    }

    public static final class Coco extends EnchantmentTurbo {
        public Coco() {
            super("COCOA_BEANS", "Cocoa Beans");
        }
    }

    public static final class Mushrooms extends EnchantmentTurbo {
        public Mushrooms() {
            super("MUSHROOM", "Mushroom");
        }
    }

    public static final class Warts extends EnchantmentTurbo {
        public Warts() {
            super("NETHER_WART", "Nether Wart");
        }
    }

    public static final class Sunflower extends EnchantmentTurbo {
        public Sunflower() {
            super("SUNFLOWER", "Sunflower");
        }
    }

    public static final class Moonflower extends EnchantmentTurbo {
        public Moonflower() {
            super("MOONFLOWER", "Moonflower");
        }
    }

    public static final class Rose extends EnchantmentTurbo {
        public Rose() {
            super("WILD_ROSE", "Wild Rose");
        }
    }
}
