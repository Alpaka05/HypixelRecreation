package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.ghoul;

import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.GHOUL, minimumRarity = Rarity.EPIC, order = 0)
public final class UndeadSlayerAbility implements PetAbility {
    private static final RarityValue<Double> XP_MULTIPLIER_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.005, 0.005, 0.0, 0.0);

    @Override
    public String getName() {
        return "Undead Slayer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String multiplier = decimalify(1 + XP_MULTIPLIER_PER_LEVEL.getForRarity(rarity) * level, 2);

        return List.of(
                "<7>Gain <b>" + multiplier + "x <7>Combat XP against",
                "<a>Zombies<7>."
        );
    }

    @PetEventHandler
    public void onSkillExperience(PetEvent.SkillExperience event) {
        if (!(event.skill() == SkillCategories.COMBAT && event.source() != null)) return;
        EntityType type = event.source().getEntityType();
        if (!(type == EntityType.ZOMBIE || type == EntityType.ZOMBIE_VILLAGER || type == EntityType.HUSK || type == EntityType.DROWNED)) return;
        event.amount(event.amount() * (1 + XP_MULTIPLIER_PER_LEVEL.getForRarity(event.rarity()) * event.level()));
    }
}
