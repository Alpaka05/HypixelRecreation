package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.black_cat;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

/** {@link net.swofty.type.skyblockgeneric.seasonal.spooky.CandyDrops} applies it. */
@PetAbilityRegistration(pet = PetHandler.BLACK_CAT, minimumRarity = Rarity.LEGENDARY, order = 0)
public final class CandyLoverAbility implements PetAbility {
    public static final double PERCENT_PER_LEVEL = 0.2;

    @Override
    public String getName() {
        return "Candy Lover";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Mobs drop Candy <a>" + decimalify(PERCENT_PER_LEVEL * level, 1) + "% <7>more often",
                "<7>during <6>Spooky Festivals<7>."
        );
    }
}
