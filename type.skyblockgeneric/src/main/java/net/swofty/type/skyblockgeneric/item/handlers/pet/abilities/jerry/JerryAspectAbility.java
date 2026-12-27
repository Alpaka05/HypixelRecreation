package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.jerry;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.JERRY, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class JerryAspectAbility implements PetAbility {
    private static final RarityValue<Double> DAMAGE_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.1, 0.5, 0.0);

    @Override
    public String getName() {
        return "Jerry";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String damage = decimalify(DAMAGE_PER_LEVEL.getForRarity(rarity) * level, 1);

        return List.of(
                "<7>Actually adds <c>" + damage + " damage <7>to",
                "<7>the Aspect of the Jerry."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, Rarity rarity, int level) {
        ItemType type = new SkyBlockItem(player.getItemInMainHand()).getItemType();
        if (!(type == ItemType.ASPECT_OF_THE_JERRY || type == ItemType.ASPECT_OF_THE_JERRY_SIGNATURE)) return ItemStatistics.empty();
        return ItemStatistics.builder()
                .withBase(ItemStatistic.DAMAGE, DAMAGE_PER_LEVEL.getForRarity(rarity) * level)
                .build();
    }
}
