package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.ender_dragon;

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

import static net.swofty.commons.StringUtility.commaify;

@PetAbilityRegistration(pet = PetHandler.ENDER_DRAGON, minimumRarity = Rarity.EPIC, order = 0)
public final class EndStrikeAbility implements PetAbility {
    private static final double PER_LEVEL = 2;

    @Override
    public String getName() {
        return "End Strike";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL * level;

        return Arrays.asList(
                "<7>Deal <a>" + commaify(value) + "% <7>more damage to <5>Ender",
                "<7>mobs."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        if (!(entity instanceof SkyBlockMob mob && mob.getMobTypes().contains(MobType.ENDER))) return ItemStatistics.empty();
        Rarity rarity = pet.getAttributeHandler().getRarity();
        int level = pet.getAttributeHandler().getPetData().getAsLevel(rarity);
        return ItemStatistics.builder()
                .withMultiplicative(ItemStatistic.DAMAGE, 1 + PER_LEVEL * level / 100)
                .build();
    }
}
