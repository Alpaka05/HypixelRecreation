package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.jade_dragon;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@PetAbilityRegistration(pet = PetHandler.JADE_DRAGON, minimumRarity = Rarity.LEGENDARY, order = 4)
public final class SymbiosisAbility implements PetAbility {

    @Override
    public String getName() {
        return "Symbiosis";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>If you own a level <a>200 Jade Dragon<7>,",
                "<7>Grants <6>+4 <stat:foraging_fortune> <7>for every",
                "<7>other unique maxed Foraging Pet that you own."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        return ItemStatistics.builder()
                .withBase(ItemStatistic.FORAGING_FORTUNE, 4D * player.getPetData().countOtherMaxedPets(pet))
                .build();
    }
}
