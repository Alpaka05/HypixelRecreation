package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.megalodon;

import net.minestom.server.entity.LivingEntity;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureMob;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.MEGALODON, minimumRarity = Rarity.EPIC, order = 0)
public final class BloodScentAbility implements PetAbility {
    private static final double MAGIC_FIND_PER_LEVEL = 0.1;

    @Override
    public String getName() {
        return "Blood Scent";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        return List.of(
                "<7>Grants <b>+" + decimalify(MAGIC_FIND_PER_LEVEL * level, 1) + " <stat:magic_find> <7>on Sharks."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, SkyBlockItem pet, @Nullable LivingEntity entity) {
        if (!(entity instanceof SeaCreatureMob creature && creature.isShark())) return ItemStatistics.empty();
        int level = pet.getAttributeHandler().getPetData().getAsLevel(pet.getAttributeHandler().getRarity());
        return ItemStatistics.builder().withBase(ItemStatistic.MAGIC_FIND, MAGIC_FIND_PER_LEVEL * level).build();
    }
}
