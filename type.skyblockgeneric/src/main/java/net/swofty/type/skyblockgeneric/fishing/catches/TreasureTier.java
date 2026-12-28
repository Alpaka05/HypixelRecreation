package net.swofty.type.skyblockgeneric.fishing.catches;

import java.util.random.RandomGenerator;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public enum TreasureTier {
    GOOD(NamedTextColor.GOLD),
    GREAT(NamedTextColor.GOLD),
    OUTSTANDING(NamedTextColor.LIGHT_PURPLE);

    private static final double GREAT_CHANCE = 10;
    private static final double OUTSTANDING_CHANCE = 1;

    private final NamedTextColor colour;

    void announce(SkyBlockPlayer player, Text reward) {
        player.sendMessage(Text.of("<color:{0}>{1} <l>{2} CATCH! </l><f>You caught {3}!", colour,
                Text.component(ItemStatistic.TREASURE_CHANCE.getColouredSymbol()), name(), reward));
    }

    public static TreasureTier roll(double qualityBonusPercent, RandomGenerator random) {
        return roll(qualityBonusPercent, 1, random);
    }

    public static TreasureTier roll(double qualityBonusPercent, double outstandingMultiplier, RandomGenerator random) {
        double multiplier = 1 + qualityBonusPercent / 100;
        double outstanding = OUTSTANDING_CHANCE * multiplier * outstandingMultiplier;
        double roll = random.nextDouble() * 100;
        if (roll < outstanding) return OUTSTANDING;
        if (roll < outstanding + GREAT_CHANCE * multiplier) return GREAT;
        return GOOD;
    }
}
