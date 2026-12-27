package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.eerie;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;

@PetAbilityRegistration(pet = PetHandler.EERIE, minimumRarity = Rarity.RARE)
public final class FearamaAbility implements PetAbility {
    @Override
    public String getName() {
        return "Fearama";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return Arrays.asList(
                "<7>Increases <c>damage <7>dealt to Primal",
                "<7>Fears and Spooky Mobs by <a>1% <7>for",
                "<7>every <5>Fear <7>you have."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        if (!(entity instanceof SkyBlockMob mob && mob.getMobTypes().contains(MobType.SPOOKY))) return ItemStatistics.empty();
        double fear = player.getStatistics().allNonPetStatistics(null, null).getOverall(ItemStatistic.FEAR);
        return ItemStatistics.builder()
                .withMultiplicative(ItemStatistic.DAMAGE, 1 + fear / 100)
                .build();
    }
}
