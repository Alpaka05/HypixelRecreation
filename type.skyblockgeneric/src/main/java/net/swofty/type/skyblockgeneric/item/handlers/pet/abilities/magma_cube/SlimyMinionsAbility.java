package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.magma_cube;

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

@PetAbilityRegistration(pet = PetHandler.MAGMA_CUBE, minimumRarity = Rarity.COMMON)
public final class SlimyMinionsAbility implements PetAbility {
    private static final RarityValue<Double> SPEED_PER_LEVEL =
            new RarityValue<>(0.2, 0.2, 0.25, 0.3, 0.3, 0.0, 0.0);
    private static final Set<ItemType> MINIONS = EnumSet.of(
            ItemType.SLIME_MINION,
            ItemType.MAGMA_CUBE_MINION);

    @Override
    public String getName() {
        return "Slimy Minions";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(SPEED_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>Slime and Magma Cube minions work",
                "<a>" + percent + "% <7>faster while on your island."
        );
    }

    @PetEventHandler
    public void onMinionSpeed(PetEvent.MinionSpeed event) {
        if (MINIONS.contains(event.minion())) event.percentage(event.percentage() + SPEED_PER_LEVEL.getForRarity(event.rarity()) * event.level());
    }
}
