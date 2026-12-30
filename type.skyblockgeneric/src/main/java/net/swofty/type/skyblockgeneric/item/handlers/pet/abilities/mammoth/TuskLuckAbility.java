package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.mammoth;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.MAMMOTH, minimumRarity = Rarity.LEGENDARY, order = 1,
        implemented = false, notImplementedReason = "awaits the Glacite Mineshafts")
public final class TuskLuckAbility implements PetAbility {
    private static final double PERCENT_PER_LEVEL = 0.1;

    @Override
    public String getName() {
        return "Tusk Luck";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Increases <c>Combat Stats <7>by <a>" + decimalify(PERCENT_PER_LEVEL * level, 1) + "% <7>while",
                "<7>in the <b>Glacite Mineshafts<7>."
        );
    }
}
