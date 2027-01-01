package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wisp;

import java.util.List;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;

/** {@link net.swofty.type.skyblockgeneric.slayer.blaze.FirePillar} applies it. */
@PetAbilityRegistration(pet = PetHandler.WISP, minimumRarity = Rarity.COMMON, order = 0)
public final class IcehammerAbility implements PetAbility {
    @Override
    public String getName() {
        return "Icehammer";
    }

    @Override
    public String getName(Rarity rarity) {
        return rarity.isAtLeast(Rarity.RARE) ? getName() : "Drophammer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Lets you break fire pillars <a>" + WispPets.PILLAR_SPEED + "x",
                "<7>faster, healing you for <c>" + WispPets.PILLAR_HEAL.getForRarity(rarity) + "% <7>of your",
                "<7>max <c>❤ <7>over <a>" + WispPets.PILLAR_HEAL_SECONDS + "s<7>."
        );
    }
}
