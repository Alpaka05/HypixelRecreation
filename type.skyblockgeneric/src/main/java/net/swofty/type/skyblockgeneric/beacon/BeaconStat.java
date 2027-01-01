package net.swofty.type.skyblockgeneric.beacon;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.statistics.ItemStatistic;

/** The statistics a beacon can grant its owners everywhere, of which one is active at a time. */
@Getter
@RequiredArgsConstructor
public enum BeaconStat {
    HEALTH(ItemStatistic.HEALTH, 10),
    DEFENSE(ItemStatistic.DEFENSE, 4),
    STRENGTH(ItemStatistic.STRENGTH, 2),
    SPEED(ItemStatistic.SPEED, 3),
    CRIT_CHANCE(ItemStatistic.CRITICAL_CHANCE, 1),
    CRIT_DAMAGE(ItemStatistic.CRITICAL_DAMAGE, 2),
    INTELLIGENCE(ItemStatistic.INTELLIGENCE, 5),
    BONUS_ATTACK_SPEED(ItemStatistic.BONUS_ATTACK_SPEED, 1),
    SEA_CREATURE_CHANCE(ItemStatistic.SEA_CREATURE_CHANCE, 1),
    MAGIC_FIND(ItemStatistic.MAGIC_FIND, 1),
    TRACKING(ItemStatistic.TRACKING, 1),
    ABILITY_DAMAGE(ItemStatistic.ABILITY_DAMAGE, 1);

    private final ItemStatistic statistic;
    private final double perTier;

    public double amount(int tier, boolean scorched) {
        return perTier * tier * (scorched ? 1.2 : 1);
    }
}
