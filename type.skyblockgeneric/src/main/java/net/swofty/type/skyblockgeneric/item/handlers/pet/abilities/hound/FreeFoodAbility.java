package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.hound;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.HOUND, minimumRarity = Rarity.EPIC, order = 1)
public final class FreeFoodAbility implements PetAbility {
    private static final double BLOCKS_PER_LEVEL = 0.3;

    @Override
    public String getName() {
        return "Free Food";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Highlights Trapper Animals within <a>" + decimalify(BLOCKS_PER_LEVEL * level, 1),
                "<7>blocks."
        );
    }

    /** How far the player's Hound smells the animals of the Trapper, 0 without one. */
    public static double radius(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || pet.getAttributeHandler().getPotentialType() != ItemType.HOUND_PET) return 0;
        Rarity rarity = pet.getAttributeHandler().getRarity();
        return rarity.isAtLeast(Rarity.EPIC) ? BLOCKS_PER_LEVEL * pet.getAttributeHandler().getPetData().getAsLevel(rarity) : 0;
    }
}
