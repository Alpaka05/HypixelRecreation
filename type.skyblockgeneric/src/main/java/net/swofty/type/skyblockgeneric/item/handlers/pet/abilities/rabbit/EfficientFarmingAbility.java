package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.rabbit;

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

@PetAbilityRegistration(pet = PetHandler.RABBIT, minimumRarity = Rarity.LEGENDARY)
public final class EfficientFarmingAbility implements PetAbility {
    private static final RarityValue<Double> SPEED_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.3, 0.3, 0.0);
    private static final Set<ItemType> MINIONS = EnumSet.of(
            ItemType.WHEAT_MINION,
            ItemType.CARROT_MINION,
            ItemType.POTATO_MINION,
            ItemType.PUMPKIN_MINION,
            ItemType.MELON_MINION,
            ItemType.MUSHROOM_MINION,
            ItemType.CACTUS_MINION,
            ItemType.COCOA_BEANS_MINION,
            ItemType.SUGAR_CANE_MINION,
            ItemType.NETHER_WART_MINION,
            ItemType.COW_MINION,
            ItemType.PIG_MINION,
            ItemType.CHICKEN_MINION,
            ItemType.SHEEP_MINION,
            ItemType.RABBIT_MINION);

    @Override
    public String getName() {
        return "Efficient Farming";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String percent = decimalify(SPEED_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<6>Farming minions <7>work <a>" + percent + "%<7>",
                "<7>faster while on your island."
        );
    }

    @PetEventHandler
    public void onMinionSpeed(PetEvent.MinionSpeed event) {
        if (MINIONS.contains(event.minion())) event.percentage(event.percentage() + SPEED_PER_LEVEL.getForRarity(event.rarity()) * event.level());
    }
}
