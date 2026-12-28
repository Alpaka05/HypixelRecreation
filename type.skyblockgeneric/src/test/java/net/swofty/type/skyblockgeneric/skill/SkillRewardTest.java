package net.swofty.type.skyblockgeneric.skill;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.File;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkillRewardTest {
    private static final File SKILLS = new File("../configuration/skyblock/skills");

    @ParameterizedTest
    @CsvSource({
            "combat, CRITICAL_CHANCE, 30", "combat, MAGIC_FIND, 20", "farming, HEALTH, 242", "fishing, HEALTH, 192",
            "mining, DEFENSE, 106", "enchanting, INTELLIGENCE, 106", "enchanting, ABILITY_DAMAGE, 30",
            "alchemy, INTELLIGENCE, 86", "carpentry, HEALTH, 50", "taming, PET_LUCK, 60", "fishing, FISHING_SPEED, 50"
    })
    void aMaxedSkillGrantsItsWholeReward(String skill, ItemStatistic statistic, double expected) {
        SkillCategory category = SkillLoader.loadFromFile(SKILLS, skill);

        assertEquals(expected, category.getStatistics(category.getHighestLevel()).getBase(statistic), 1e-6);
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "1, 0.04", "50, 2", "51, 2.01", "60, 2.1"})
    void warriorSlowsDownAfterCombatFifty(int level, double expected) {
        SkillCategory combat = SkillLoader.loadFromFile(SKILLS, "combat");

        assertEquals(1 + expected, combat.getStatistics(level).getAdditive(ItemStatistic.DAMAGE), 1e-6);
    }
}
