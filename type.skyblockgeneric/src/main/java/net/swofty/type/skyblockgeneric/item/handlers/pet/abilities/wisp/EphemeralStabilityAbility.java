package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wisp;

import java.util.List;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;

@PetAbilityRegistration(pet = PetHandler.WISP, minimumRarity = Rarity.LEGENDARY, order = 4)
public final class EphemeralStabilityAbility implements PetAbility {
    @Override
    public String getName() {
        return "Ephemeral Stability";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of("<7>Regenerate mana <b>40% <7>faster.");
    }

    @PetEventHandler
    public void onManaRegen(PetEvent.ManaRegen event) {
        event.amount(event.amount() * 1.4);
    }
}
