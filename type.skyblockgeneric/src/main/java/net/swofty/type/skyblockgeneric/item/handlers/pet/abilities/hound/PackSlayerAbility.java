package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.hound;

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

@PetAbilityRegistration(pet = PetHandler.HOUND, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class PackSlayerAbility implements PetAbility {
    private static final double BASE = 1.0;
    private static final double PER_LEVEL = 0.005;

    @Override
    public String getName() {
        return "Pack Slayer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String multiplier = decimalify(BASE + PER_LEVEL * level, 3);

        return List.of(
                "<7>Gain <b>+" + multiplier + "x <7>Combat XP against <a>Wolves<7>."
        );
    }

    @PetEventHandler
    public void onSkillExperience(PetEvent.SkillExperience event) {
        if (!(event.skill() == SkillCategories.COMBAT && event.source() != null)) return;
        EntityType type = event.source().getEntityType();
        if (!(type == EntityType.WOLF)) return;
        event.amount(event.amount() * (BASE + PER_LEVEL * event.level()));
    }
}
