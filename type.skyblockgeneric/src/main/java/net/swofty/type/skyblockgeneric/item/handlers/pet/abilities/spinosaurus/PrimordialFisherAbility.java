package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.spinosaurus;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.SPINOSAURUS, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class PrimordialFisherAbility implements PetAbility {
    private static final double PER_LEVEL = 0.5;

    @Override
    public String getName() {
        return "Primordial Fisher";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL * level;

        return List.of(
                "<7>Increases this pet's base stats by",
                "<a>" + decimalify(value, 1) + "% <7>during <b>rain<7>."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        if (!(player.getInstance() != null && player.getInstance().getWeather().rainLevel() > 0)) return ItemStatistics.empty();
        int level = pet.getAttributeHandler().getPetData().getAsLevel(pet.getAttributeHandler().getRarity());
        return ItemStatistics.multiply(pet.getComponent(PetComponent.class).getStatistics(pet), PER_LEVEL * level / 100);
    }
}
