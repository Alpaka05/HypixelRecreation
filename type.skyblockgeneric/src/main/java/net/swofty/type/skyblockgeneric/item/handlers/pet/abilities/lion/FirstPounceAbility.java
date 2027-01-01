package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.lion;

import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.LION, minimumRarity = Rarity.RARE)
public final class FirstPounceAbility implements PetAbility {
    private static final RarityValue<Double> EFFECTIVENESS_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.75, 1.0, 1.0, 0.0, 0.0);

    @Override
    public String getName() {
        return "First Pounce";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(EFFECTIVENESS_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>First Strike, Triple-Strike, and",
                "<d><l>Combo<r> <7>are <a>" + percent + "% <7>more",
                "<7>effective."
        );
    }

    /** What the strength of First Strike, Triple-Strike and Combo is multiplied with. */
    public static double multiplier(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || player.getPetData().getAbilities(pet).stream().noneMatch(FirstPounceAbility.class::isInstance)) return 1;
        Rarity rarity = pet.getAttributeHandler().getRarity();
        return 1 + EFFECTIVENESS_PER_LEVEL.getForRarity(rarity) * pet.getAttributeHandler().getPetData().getAsLevel(rarity) / 100;
    }
}
