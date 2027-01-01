package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.wisp;

import java.util.ArrayList;
import java.util.List;
import net.swofty.commons.StringUtility;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.slayer.blaze.SmolderingPolarization;

/** Counts the Blazes killed on the pet itself; {@link WispPets} turns them into defense. */
@PetAbilityRegistration(pet = PetHandler.WISP, minimumRarity = Rarity.COMMON, order = 1)
public final class BulwarkAbility implements PetAbility {
    @Override
    public String getName() {
        return "Bulwark";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of("<7>Kill Blazes to gain defense against", "<7>them and demons.");
    }

    @Override
    public List<String> getDescription(SkyBlockItem pet, Rarity rarity, int level) {
        PetData data = pet.getAttributeHandler().getPetData();
        WispPets.Bulwark reached = WispPets.bulwark(data);
        List<String> lines = new ArrayList<>(getDescription(rarity, level));
        lines.add("<7>Bonus: <a>+" + reached.defense() + "<stat:defense:> <7>& <f>+" + reached.trueDefense() + "<stat:true_defense:>");
        WispPets.Bulwark next = WispPets.nextBulwark(data);
        lines.add(next == null ? "<a><l>MAXED OUT!" : "<7>Next Upgrade: <a>+" + next.defense() + " <7>& <f>+" + next.trueDefense()
                + " <8>(<a>" + StringUtility.commaify(data.getBlazeKills()) + "<7>/<c>" + StringUtility.commaify(next.kills()) + "<8>)");
        return lines;
    }

    @PetEventHandler
    public void onKill(PetEvent.KilledMob event) {
        if (!SmolderingPolarization.isBlaze(event.mob())) return;
        PetData data = event.pet().getAttributeHandler().getPetData();
        data.setBlazeKills(data.getBlazeKills() + 1);
    }
}
