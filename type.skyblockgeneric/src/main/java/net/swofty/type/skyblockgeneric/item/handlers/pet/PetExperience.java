package net.swofty.type.skyblockgeneric.item.handlers.pet;

import lombok.experimental.UtilityClass;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;

@UtilityClass
public class PetExperience {
    private static final double FISHING_MULTIPLIER = 1.5;

    /**
     * Pet experience for an amount of Skill XP, before Taming and pet items.
     */
    public static double base(SkillCategories petSkill, SkillCategories skill, double skillExperience) {
        double experience = switch (skill) {
            case CARPENTRY, TAMING, RUNECRAFTING -> 0;
            case FISHING -> skillExperience * FISHING_MULTIPLIER;
            default -> skillExperience;
        };
        if (petSkill == skill) return experience;
        boolean isSlowSkill = skill == SkillCategories.ALCHEMY || skill == SkillCategories.ENCHANTING;
        return experience / (isSlowSkill ? 12 : 3);
    }

    public static double withGrowth(double baseExperience, int tamingLevel, double heldItemGrowth) {
        return baseExperience * (1 + (tamingLevel + heldItemGrowth) / 100);
    }
}
