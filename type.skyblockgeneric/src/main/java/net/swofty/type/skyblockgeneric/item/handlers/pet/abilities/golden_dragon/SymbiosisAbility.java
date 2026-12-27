package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.golden_dragon;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;

import java.util.List;

@PetAbilityRegistration(pet = PetHandler.GOLDEN_DRAGON, minimumRarity = Rarity.LEGENDARY, order = 4)
public final class SymbiosisAbility implements PetAbility {
    @Override
    public String getName() {
        return "Symbiosis";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>If you own a level <a>200 Golden Dragon<7>, gain",
                "<6>+5 coins <7>per monster kill for every other",
                "<7>unique maxed Combat Pet that you own."
        );
    }

    @PetEventHandler
    public void onKill(PetEvent.KilledMob event) {
        int coins = 5 * event.player().getPetData().countOtherMaxedPets(event.pet());
        if (coins > 0) event.player().addCoins(coins);
    }
}
