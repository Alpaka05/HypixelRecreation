package net.swofty.type.skyblockgeneric.skilltree;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.swofty.commons.skyblock.statistics.ItemStatistic;

import java.util.Random;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public enum LotteryBuff {
    FIG_FORTUNE(ItemStatistic.FIG_FORTUNE, 50, "Gain <6>+50 <stat:fig_fortune><f>."),
    MANGROVE_FORTUNE(ItemStatistic.MANGROVE_FORTUNE, 50, "Gain <6>+50 <stat:mangrove_fortune><f>."),
    HELIX_FORTUNE(ItemStatistic.HELIX_FORTUNE, 50, "Gain <6>+50 <stat:helix_fortune><f>."),
    SWEEP(ItemStatistic.SWEEP, 10, "Gain <2>+10 <stat:sweep><f>.");

    private final ItemStatistic statistic;
    private final double amount;
    private final String description;

    /**
     * Derived from the player and the day like {@link SkyMallBuff}.
     */
    public static LotteryBuff forDay(UUID player, long skyBlockDay) {
        return values()[new Random(player.hashCode() * 31L + skyBlockDay).nextInt(values().length)];
    }
}
