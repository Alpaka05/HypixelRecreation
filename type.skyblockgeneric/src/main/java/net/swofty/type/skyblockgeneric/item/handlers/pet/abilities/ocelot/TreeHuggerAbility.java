package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.ocelot;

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

@PetAbilityRegistration(pet = PetHandler.OCELOT, minimumRarity = Rarity.RARE)
public final class TreeHuggerAbility implements PetAbility {
    private static final RarityValue<Double> SPEED_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.3, 0.3, 0.3, 0.0, 0.0);
    private static final Set<ItemType> MINIONS = EnumSet.of(
            ItemType.OAK_MINION,
            ItemType.SPRUCE_MINION,
            ItemType.BIRCH_MINION,
            ItemType.DARK_OAK_MINION,
            ItemType.ACACIA_MINION,
            ItemType.JUNGLE_MINION);

    @Override
    public String getName() {
        return "Tree Hugger";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(SPEED_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>Foraging minions work <a>" + percent + "%",
                "<a><7>faster while on your island."
        );
    }

    @PetEventHandler
    public void onMinionSpeed(PetEvent.MinionSpeed event) {
        if (MINIONS.contains(event.minion())) event.percentage(event.percentage() + SPEED_PER_LEVEL.getForRarity(event.rarity()) * event.level());
    }
}
