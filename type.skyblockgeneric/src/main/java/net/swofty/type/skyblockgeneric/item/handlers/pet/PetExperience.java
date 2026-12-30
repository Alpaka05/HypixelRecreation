package net.swofty.type.skyblockgeneric.item.handlers.pet;

import lombok.experimental.UtilityClass;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.entity.PetEntityImpl;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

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

    public static void add(SkyBlockPlayer player, SkyBlockItem pet, double experience) {
        ItemAttributePetData.PetData petData = pet.getAttributeHandler().getPetData();
        Rarity rarity = pet.getAttributeHandler().getRarity();
        if (!petData.addExperience(experience, rarity)) return;

        player.sendMessage("<a>Your {} <a>leveled up to level <9>{}<a>!",
                Text.of("<color:{}>{}", rarity.getColor(), pet.getComponent(PetComponent.class).getPetName()),
                petData.getAsLevel(rarity));
        PetEntityImpl entity = player.getPetData().getEnabledPetEntityImpl();
        if (entity != null) entity.refreshName();
    }

    public static double withGrowth(double baseExperience, int tamingLevel, double heldItemGrowth) {
        return baseExperience * (1 + (tamingLevel + heldItemGrowth) / 100);
    }
}
