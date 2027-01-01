package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wisp;

import java.util.List;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;

/** {@link WispPets#combatWisdom} applies it. */
@PetAbilityRegistration(pet = PetHandler.WISP, minimumRarity = Rarity.COMMON, order = 2)
public final class BlazeSlayerAbility implements PetAbility {
    @Override
    public String getName() {
        return "Blaze Slayer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Gain <3>+" + StringUtility.decimalify(WispPets.WISDOM_PER_LEVEL.getForRarity(rarity) * level, 2)
                        + " <stat:combat_wisdom> <7>towards",
                "<6>Blazes<7>."
        );
    }
}
