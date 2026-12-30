package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.mole;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.MOLE, minimumRarity = Rarity.LEGENDARY, order = 1,
        implemented = false, notImplementedReason = "awaits Automaton mobs")
public final class MagneticNoseAbility implements PetAbility {
    private static final RarityValue<Double> MAGIC_FIND_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.1, 0.0, 0.0);

    @Override
    public String getName() {
        return "Magnetic Nose";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String magicFind = decimalify(MAGIC_FIND_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>Grants <b>+" + magicFind + " <stat:magic_find> <7>on",
                "<9>Automatons<7>."
        );
    }
}
