package net.swofty.type.skyblockgeneric.item.pet;

import net.swofty.type.skyblockgeneric.item.handlers.pet.PetExperience;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PetExperienceTest {
    @ParameterizedTest
    @CsvSource({
            "COMBAT,COMBAT,120", "COMBAT,FARMING,40", "MINING,MINING,120", "FISHING,FISHING,180",
            "COMBAT,FISHING,60", "COMBAT,ALCHEMY,10", "ENCHANTING,ENCHANTING,120", "FARMING,ENCHANTING,10",
            "COMBAT,CARPENTRY,0", "COMBAT,TAMING,0", "COMBAT,RUNECRAFTING,0"
    })
    void skillDecidesHowMuchExperienceThePetGets(SkillCategories pet, SkillCategories skill, double expected) {
        assertEquals(expected, PetExperience.base(pet, skill, 120), 0.0001);
    }

    @Test
    void tamingAndHeldItemAddUp() {
        assertEquals(170, PetExperience.withGrowth(100, 40, 30), 0.0001);
    }
}
