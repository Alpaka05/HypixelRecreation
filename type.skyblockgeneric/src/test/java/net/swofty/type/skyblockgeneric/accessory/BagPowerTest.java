package net.swofty.type.skyblockgeneric.accessory;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BagPowerTest {
    /** The statistics the power stones promise in their lore on Hypixel. */
    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            SCORCHED_BOOKS | 35 | STRENGTH 80.99, CRITICAL_DAMAGE 92.56, BONUS_ATTACK_SPEED 17.36 | FEROCITY 7
            VITAMIN_DEATH | 30 | HEALTH 323.97 | HEALTH 200
            HAZMAT_ENDERMAN | 30 | HEALTH 80.99, DEFENSE 57.85, STRENGTH 57.85, CRITICAL_DAMAGE 57.85, BONUS_ATTACK_SPEED 10.41, INTELLIGENCE 86.78, SPEED 5.79 | DEFENSE 100, STRENGTH 50
            MANDRAA | 30 | STRENGTH 115.7, CRITICAL_DAMAGE 115.7 | STRENGTH 25, CRITICAL_DAMAGE 25
            ECCENTRIC_PAINTING | 25 | STRENGTH -23.14, CRITICAL_DAMAGE -23.14, INTELLIGENCE 416.54 | ABILITY_DAMAGE 5
            BUBBA_BLISTER | 25 | HEALTH 48.6, DEFENSE -92.56, TRUE_DEFENSE 7.87, STRENGTH 57.85, CRITICAL_CHANCE 9.26, CRITICAL_DAMAGE 104.13, BONUS_ATTACK_SPEED 17.36 | COMBAT_WISDOM 2
            HORNS_OF_TORMENT | 25 | STRENGTH 53.22, INTELLIGENCE 267.28 | CRITICAL_DAMAGE 50
            MAGMA_URCHIN | 25 | STRENGTH 46.28, CRITICAL_DAMAGE 185.13 | BONUS_ATTACK_SPEED 15
            PRECIOUS_PEARL | 25 | HEALTH 129.59, DEFENSE 138.85 | -
            END_STONE_SHULKER | 20 | HEALTH 161.99, DEFENSE 92.56, INTELLIGENCE 34.71 | HEALTH 100, DEFENSE 50
            BEATING_HEART | 20 | STRENGTH 104.13, CRITICAL_DAMAGE 104.13, INTELLIGENCE 34.71 | BONUS_ATTACK_SPEED 10
            SUNFLOWER_BUTTER | 20 | BONUS_ATTACK_SPEED 20.83, SPEED 23.14 | BONUS_ATTACK_SPEED 5
            CHOCOLATE_CHIP | 20 | HEALTH 97.19, TRUE_DEFENSE 15.74, CRITICAL_CHANCE 4.63, BONUS_ATTACK_SPEED 6.94, INTELLIGENCE 52.07 | SPEED 25
            ACACIA_BIRDHOUSE | 20 | HEALTH 16.2, STRENGTH 173.56, CRITICAL_DAMAGE 46.28 | FEROCITY 4
            GLACITE_SHARD | 20 | DEFENSE 127.27, TRUE_DEFENSE 17.7 | TRUE_DEFENSE 10, STRENGTH 25, CRITICAL_DAMAGE 25
            FURBALL | 20 | DEFENSE 46.28, STRENGTH 23.14, CRITICAL_DAMAGE 92.56, BONUS_ATTACK_SPEED 20.83 | STRENGTH 15, CRITICAL_DAMAGE 15
            DIAMOND_FLESH | 20 | DEFENSE 231.41 | TRUE_DEFENSE 10
            OBSIDIAN_TABLET | 20 | HEALTH 55.08, DEFENSE 39.34, STRENGTH 39.34, CRITICAL_CHANCE 15.74, CRITICAL_DAMAGE 39.34, INTELLIGENCE 59.01, SPEED 9.26 | HEALTH 150, STRENGTH 40
            DARK_ORB | 20 | STRENGTH 46.28, CRITICAL_DAMAGE 173.56, SPEED 5.79 | BONUS_ATTACK_SPEED 3, FEROCITY 3
            ENDER_MONOCLE | 15 | INTELLIGENCE 347.11 | ABILITY_DAMAGE 3
            LUXURIOUS_SPOOL | 15 | CRITICAL_DAMAGE 219.84, SPEED 5.79 | BONUS_ATTACK_SPEED 5
            ROCK_CANDY | 15 | HEALTH 145.79, DEFENSE 104.13, SPEED 11.57 | SPEED 5
            DISPLACED_LEECH | 10 | HEALTH 32.4, STRENGTH 138.85, CRITICAL_CHANCE 9.26, CRITICAL_DAMAGE 46.28 | INTELLIGENCE 100
            """)
    void stonePowersMatchTheLoreOfTheirStoneAt250AccessoryPower(ItemType stone, int combatLevel, String statistics,
                                                               String uniqueBonus) {
        BagPower power = BagPower.fromStone(stone);
        assertNotNull(power);
        assertEquals(combatLevel, power.getCombatLevel());
        assertStatistics(parse(statistics), power.scaledStatistics(250));
        assertStatistics(parse(uniqueBonus), power.uniqueStatistics());
    }

    /** Lore of the Inspired power in Hypixel's Loadouts menu, taken at 500 Accessory Power. */
    @Test
    void inspiredMatchesHypixelAt500AccessoryPower() {
        assertStatistics(parse("HEALTH 31.02, DEFENSE 22.15, STRENGTH 88.62, CRITICAL_CHANCE 17.72, "
                + "CRITICAL_DAMAGE 66.46, INTELLIGENCE 299.09"), BagPower.INSPIRED.statistics(500));
    }

    @Test
    void theUniqueBonusDoesNotScale() {
        assertEquals(0, AccessoryPower.statMultiplier(0));
        assertStatistics(parse("BONUS_ATTACK_SPEED 10"), BagPower.BLOODY.statistics(0));
        assertEquals(18.46, AccessoryPower.statMultiplier(500), 0.005);
        assertEquals(18.46 * 24 * 0.45, BagPower.BLOODY.statistics(500).getBase(ItemStatistic.STRENGTH), 0.05);
    }

    private static Map<ItemStatistic, Double> parse(String statistics) {
        Map<ItemStatistic, Double> parsed = new EnumMap<>(ItemStatistic.class);
        if (statistics.equals("-")) return parsed;
        Arrays.stream(statistics.split(", ")).map(entry -> entry.split(" "))
                .forEach(entry -> parsed.put(ItemStatistic.valueOf(entry[0]), Double.parseDouble(entry[1])));
        return parsed;
    }

    private static void assertStatistics(Map<ItemStatistic, Double> expected, ItemStatistics actual) {
        for (ItemStatistic statistic : ItemStatistic.values()) {
            assertEquals(expected.getOrDefault(statistic, 0D), actual.getBase(statistic), 0.0051, statistic.name());
        }
    }
}
