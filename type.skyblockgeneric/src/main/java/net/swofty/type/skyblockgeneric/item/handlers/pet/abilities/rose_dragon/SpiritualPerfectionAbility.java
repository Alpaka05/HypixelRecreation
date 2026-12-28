package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.rose_dragon;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;

import java.util.List;

@PetAbilityRegistration(pet = PetHandler.ROSE_DRAGON, minimumRarity = Rarity.LEGENDARY, order = 3)
public final class SpiritualPerfectionAbility implements PetAbility {
    @Override
    public String getName() {
        return "Spiritual Perfection";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Gain <a>20% <7>more <c>Copper <7>from <a>Garden",
                "<a>Visitors<7> and from analyzing <e>Mutations<7>."
        );
    }

    @PetEventHandler
    public void onResourceGain(PetEvent.ResourceGain event) {
        if (event.resource() == PetEvent.Resource.COPPER) event.amount(event.amount() * 1.2);
    }
}
