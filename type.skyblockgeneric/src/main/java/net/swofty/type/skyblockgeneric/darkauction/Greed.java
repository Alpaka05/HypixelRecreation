package net.swofty.type.skyblockgeneric.darkauction;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.List;

/** The Damage and Strength a Midas' Sword gains from the price paid for it. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Greed {
    private static final List<Step> REGULAR = List.of(
            new Step(1_000_000, 50_000),
            new Step(2_500_000, 100_000),
            new Step(7_500_000, 200_000),
            new Step(25_000_000, 500_000),
            new Step(50_000_000, 1_000_000));
    private static final List<Step> FRAGGED = List.of(
            new Step(1_000_000, 50_000),
            new Step(2_500_000, 100_000),
            new Step(7_500_000, 200_000),
            new Step(25_000_000, 500_000),
            new Step(100_000_000, 1_000_000),
            new Step(130_000_000, 1_500_000),
            new Step(150_000_000, 2_000_000),
            new Step(250_000_000, 4_000_000));

    public static int bonus(long pricePaid, boolean fragged) {
        long bonus = 0;
        long from = 0;
        for (Step step : fragged ? FRAGGED : REGULAR) {
            if (pricePaid <= from) break;
            bonus += (Math.min(pricePaid, step.upTo) - from) / step.coinsPerPoint;
            from = step.upTo;
        }
        return (int) bonus;
    }

    private record Step(long upTo, long coinsPerPoint) {
    }
}
