package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.slug;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.SLUG, minimumRarity = Rarity.EPIC, order = 0)
public final class SlowAndSteadyAbility implements PetAbility {
    private static final RarityValue<Double> CATCH_TIME_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.5, 0.5, 0.0, 0.0);

    @Override
    public String getName() {
        return "Slow and Steady";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(CATCH_TIME_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>When fishing in the <c>Crimson Isle<7>,",
                "<a>Slugfish <7>take <a>" + percent + "% <7>less time to catch."
        );
    }

    public static double catchTimeReduction(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || pet.getAttributeHandler().getPotentialType() != ItemType.SLUG_PET) return 0;
        int level = pet.getAttributeHandler().getPetData().getAsLevel(pet.getAttributeHandler().getRarity());
        return CATCH_TIME_PER_LEVEL.getForRarity(pet.getAttributeHandler().getRarity()) * level / 100;
    }
}
