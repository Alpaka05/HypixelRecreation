package net.swofty.type.skyblockgeneric.potion;

import lombok.Getter;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.jetbrains.annotations.Nullable;

/** Century Cakes, each good for 48 hours of a small bonus. The Rift Time cake has no effect without the Rift. */
@Getter
public enum CenturyCake {
    EPOCH_CAKE_PINK(ItemStatistic.HEALTH, 10),
    EPOCH_CAKE_GREEN(ItemStatistic.DEFENSE, 3),
    EPOCH_CAKE_RED(ItemStatistic.STRENGTH, 2),
    EPOCH_CAKE_YELLOW(ItemStatistic.SPEED, 10),
    EPOCH_CAKE_AQUA(ItemStatistic.INTELLIGENCE, 5),
    EPOCH_CAKE_BLUE(ItemStatistic.SEA_CREATURE_CHANCE, 1),
    EPOCH_CAKE_BLACK(ItemStatistic.MAGIC_FIND, 1),
    EPOCH_CAKE_ORANGE(ItemStatistic.FEROCITY, 2),
    EPOCH_CAKE_PURPLE(ItemStatistic.PET_LUCK, 1),
    EPOCH_CAKE_BROWN(ItemStatistic.FARMING_FORTUNE, 5),
    EPOCH_CAKE_WHITE(ItemStatistic.FORAGING_FORTUNE, 5),
    EPOCH_CAKE_CYAN(ItemStatistic.MINING_FORTUNE, 5),
    EPOCH_CAKE_DARK_GREEN(ItemStatistic.VITALITY, 1),
    EPOCH_CAKE_GRAY(ItemStatistic.TRUE_DEFENSE, 1),
    EPOCH_CAKE_SILVER(ItemStatistic.COLD_RESISTANCE, 1),
    EPOCH_CAKE_SEVEN_SEAS(ItemStatistic.TREASURE_CHANCE, 1),
    EPOCH_CAKE_STARBORN(ItemStatistic.HUNTER_FORTUNE, 1),
    EPOCH_CAKE_EXPIRED(ItemStatistic.SWEEP, 5),
    EPOCH_CAKE_HEPHAESTUS(ItemStatistic.TRACKING, 1);

    public static final long DURATION_MS = 48 * 3_600_000L;

    private final ItemStatistic statistic;
    private final int amount;

    CenturyCake(ItemStatistic statistic, int amount) {
        this.statistic = statistic;
        this.amount = amount;
    }

    public ItemStatistics statistics() {
        return ItemStatistics.builder().withBase(statistic, (double) amount).build();
    }

    public static @Nullable CenturyCake of(@Nullable ItemType type) {
        return type == null ? null : fromName(type.name());
    }

    public static @Nullable CenturyCake fromName(@Nullable String name) {
        for (CenturyCake cake : values()) {
            if (cake.name().equals(name)) return cake;
        }
        return null;
    }
}
