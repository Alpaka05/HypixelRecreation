package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.enderman;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.ENDERMAN, minimumRarity = Rarity.MYTHIC)
public final class EndermanSlayerAbility implements PetAbility {
    private static final double BASE = 1.0;
    private static final double PER_LEVEL = 0.005;

    @Override
    public String getName() {
        return "Enderman Slayer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = BASE + PER_LEVEL * level;

        return List.of(
                "<7>Gain <b>" + decimalify(value, 3) + "x <7>Combat XP against <a>Endermen<7>."
        );
    }

    @PetEventHandler
    public void onSkillExperience(PetEvent.SkillExperience event) {
        if (!(event.skill() == SkillCategories.COMBAT && event.source() != null)) return;
        EntityType type = event.source().getEntityType();
        if (!(type == EntityType.ENDERMAN)) return;
        event.amount(event.amount() * (BASE + PER_LEVEL * event.level()));
    }
}
