package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.tyrannosaurus;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.TYRANNOSAURUS, minimumRarity = Rarity.LEGENDARY)
public final class TyrantAbility implements PetAbility {
    private static final double PER_LEVEL = 1.0;

    @Override
    public String getName() {
        return "Tyrant";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL * level;

        return List.of(
                "<7>Combat stats granted by pet items on",
                "<7>this pet are increased by <a>" + decimalify(value, 1) + "%<7>."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        PetItemComponent heldItem = PetItemComponent.getHeldBy(pet);
        if (heldItem == null) return ItemStatistics.empty();
        PetComponent component = pet.getComponent(PetComponent.class);
        ItemStatistics granted = component.getStatistics(pet).sub(component.getStatisticsWithoutItem(pet));
        int level = pet.getAttributeHandler().getPetData().getAsLevel(pet.getAttributeHandler().getRarity());
        ItemStatistics.Builder builder = ItemStatistics.builder();
        for (ItemStatistic statistic : ItemStatistic.COMBAT_STATS) {
            builder.withBase(statistic, granted.getOverall(statistic) * PER_LEVEL * level / 100);
        }
        return builder.build();
    }
}
