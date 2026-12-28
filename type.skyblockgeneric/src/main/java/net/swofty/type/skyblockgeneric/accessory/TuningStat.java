package net.swofty.type.skyblockgeneric.accessory;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;

import java.util.EnumMap;
import java.util.Map;

@Getter
@RequiredArgsConstructor
public enum TuningStat {
    HEALTH(ItemStatistic.HEALTH, 5),
    DEFENSE(ItemStatistic.DEFENSE, 1),
    SPEED(ItemStatistic.SPEED, 1.5),
    STRENGTH(ItemStatistic.STRENGTH, 1),
    CRIT_DAMAGE(ItemStatistic.CRITICAL_DAMAGE, 1),
    CRIT_CHANCE(ItemStatistic.CRITICAL_CHANCE, 0.2),
    ATTACK_SPEED(ItemStatistic.BONUS_ATTACK_SPEED, 0.3),
    INTELLIGENCE(ItemStatistic.INTELLIGENCE, 2);

    private final ItemStatistic statistic;
    private final double perPoint;

    public static int points(Map<TuningStat, Integer> tuning) {
        return tuning.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Cuts a tuning down to the points that are available, for when Accessory Power was lost since it was made. */
    public static Map<TuningStat, Integer> limit(Map<TuningStat, Integer> tuning, int availablePoints) {
        Map<TuningStat, Integer> limited = new EnumMap<>(TuningStat.class);
        int left = availablePoints;
        for (TuningStat stat : values()) {
            int points = Math.min(left, tuning.getOrDefault(stat, 0));
            if (points <= 0) continue;
            limited.put(stat, points);
            left -= points;
        }
        return limited;
    }

    public static ItemStatistics statistics(Map<TuningStat, Integer> tuning) {
        ItemStatistics.Builder builder = ItemStatistics.builder();
        tuning.forEach((stat, points) -> builder.withBase(stat.statistic, points * stat.perPoint));
        return builder.build();
    }
}
