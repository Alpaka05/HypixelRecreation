package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.pigman;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.PIGMAN, minimumRarity = Rarity.COMMON)
public final class BaconFarmerAbility implements PetAbility {
    private static final RarityValue<Double> SPEED_PER_LEVEL =
            new RarityValue<>(0.1, 0.2, 0.2, 0.3, 0.3, 0.0, 0.0);
    private static final Set<ItemType> MINIONS = EnumSet.of(
            ItemType.PIG_MINION);

    @Override
    public String getName() {
        return "Bacon Farmer";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(SPEED_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<6>Pig minions <7>work <a>" + percent + "%<7> faster",
                "<7>while on your island."
        );
    }

    @PetEventHandler
    public void onMinionSpeed(PetEvent.MinionSpeed event) {
        if (MINIONS.contains(event.minion())) event.percentage(event.percentage() + SPEED_PER_LEVEL.getForRarity(event.rarity()) * event.level());
    }
}
