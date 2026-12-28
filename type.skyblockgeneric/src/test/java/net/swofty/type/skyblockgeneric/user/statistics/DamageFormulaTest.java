package net.swofty.type.skyblockgeneric.user.statistics;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static net.swofty.commons.skyblock.statistics.ItemStatistic.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Worked examples of hypixelskyblock.minecraft.wiki/w/Damage_Calculation and the pages of the single stats. */
class DamageFormulaTest {
    private static final ItemStatistics NOTHING = ItemStatistics.empty();

    private static ItemStatistics attacker(double weaponDamage, double strength, double critDamage) {
        return ItemStatistics.add(ItemStatistic.getOfAllBaseValues(), ItemStatistics.builder()
                .withBase(DAMAGE, weaponDamage).withBase(STRENGTH, strength)
                .withBase(CRITICAL_DAMAGE, critDamage - 50).withBase(CRITICAL_CHANCE, 100D).build());
    }

    private static double damage(ItemStatistics attacker, ItemStatistics target) {
        return PlayerStatistics.runPrimaryDamageFormula(attacker, target).getKey();
    }

    @Test
    void weaponDamageStrengthAndCritDamageMultiply() {
        assertEquals((5 + 160) * 5 * 6, damage(attacker(160, 400, 500), NOTHING), 1e-6);
    }

    @Test
    void additiveBonusesAddUpAndMultiplicativeOnesMultiply() {
        ItemStatistics attacker = attacker(95, 0, 0);
        assertEquals(100, damage(attacker, NOTHING), 1e-6);

        ItemStatistics additive = attacker.addAdditive(DAMAGE, 1D).addAdditive(DAMAGE, 2.5);
        assertEquals(450, damage(additive, NOTHING), 1e-6);

        ItemStatistics both = ItemStatistics.add(ItemStatistics.add(additive,
                        ItemStatistics.builder().withMultiplicative(DAMAGE, 1.15).build()),
                ItemStatistics.builder().withMultiplicative(DAMAGE, 3.5).build());
        assertEquals(1811.25, damage(both, NOTHING), 1e-6);
    }

    @Test
    void defenseTakesItsShareOfTheDamage() {
        ItemStatistics tankZombie = ItemStatistics.builder().withBase(DEFENSE, 2000D).build();

        assertEquals(1000 / 21D, damage(attacker(995, 0, 0), tankZombie), 1e-6);
    }

    @ParameterizedTest
    @CsvSource({"0, 10", "5, 10", "6, 9", "17, 9", "18, 8", "53, 7", "54, 6", "81, 6", "82, 5", "100, 5"})
    void attackSpeedRoundsToTheNearestTick(double attackSpeed, long ticks) {
        assertEquals(ticks, PlayerStatistics.invulnerabilityTicks(attackSpeed));
    }

    @ParameterizedTest
    @CsvSource({"9, 0", "10, 1", "99, 4", "100, 5", "324, 9", "325, 10", "499, 12", "500, 13", "900, 13"})
    void petScoreGrantsMagicFindAtItsThresholds(int petScore, double magicFind) {
        assertEquals(magicFind, PlayerStatistics.petScoreMagicFind(petScore));
    }

    @Test
    void statisticsStopAtTheirCaps() {
        ItemStatistics statistics = ItemStatistics.builder().withBase(FEROCITY, 900D).withBase(BONUS_ATTACK_SPEED, 300D)
                .withBase(SWING_RANGE, 40D).withBase(MAGIC_FIND, 900D).withBase(SPEED, 900D).build();

        assertEquals(500, statistics.getOverall(FEROCITY));
        assertEquals(100, statistics.getOverall(BONUS_ATTACK_SPEED));
        assertEquals(15, statistics.getOverall(SWING_RANGE));
        assertEquals(500, statistics.getOverall(MAGIC_FIND));
        assertEquals(400, statistics.getOverall(SPEED));
    }
}
