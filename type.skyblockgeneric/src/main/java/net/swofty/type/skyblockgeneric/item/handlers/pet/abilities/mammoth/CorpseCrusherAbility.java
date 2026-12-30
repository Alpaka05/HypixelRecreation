package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.mammoth;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;

import java.util.List;

import static net.swofty.commons.StringUtility.commaify;

@PetAbilityRegistration(pet = PetHandler.MAMMOTH, minimumRarity = Rarity.LEGENDARY, order = 2,
        implemented = false, notImplementedReason = "awaits a Frozen Corpse loot system in Glacite Mineshafts")
public final class CorpseCrusherAbility implements PetAbility {
    private static final int POWDER_PER_LEVEL = 10;

    @Override
    public String getName() {
        return "Corpse Crusher";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Grants <b>+" + commaify(POWDER_PER_LEVEL * level) + " <7>bonus <b>Glacite Powder",
                "<7>when looting a <b>Frozen Corpse<7>."
        );
    }
}
