package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.blaze;

import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.skyblock.item.ItemType;
import java.util.Set;
import java.util.EnumSet;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.BLAZE, minimumRarity = Rarity.RARE, order = 1)
public final class BlingArmorAbility implements PetAbility {
    private static final Set<ItemType> BLAZE_ARMOR = EnumSet.of(
            ItemType.BLAZE_HELMET, ItemType.BLAZE_CHESTPLATE, ItemType.BLAZE_LEGGINGS, ItemType.BLAZE_BOOTS,
            ItemType.FROZEN_BLAZE_HELMET, ItemType.FROZEN_BLAZE_CHESTPLATE, ItemType.FROZEN_BLAZE_LEGGINGS, ItemType.FROZEN_BLAZE_BOOTS);
    private static final RarityValue<Double> PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.35, 0.4, 0.4, 0.0, 0.0);

    @Override
    public String getName() {
        return "Bling Armor";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL.getForRarity(rarity) * level;

        return List.of(
                "<7>Upgrades <c>Blaze Armor <7>stats",
                "<7>and ability by <a>" + decimalify(value, 2) + "%<7>"
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, Rarity rarity, int level) {
        return ItemStatistics.multiply(player.getStatistics().wornArmorStatistics(BLAZE_ARMOR::contains),
                PER_LEVEL.getForRarity(rarity) * level / 100);
    }

    /** What the damage of the Blazing Aura is multiplied with. */
    public static double auraMultiplier(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || player.getPetData().getAbilities(pet).stream().noneMatch(BlingArmorAbility.class::isInstance)) return 1;
        Rarity rarity = pet.getAttributeHandler().getRarity();
        return 1 + PER_LEVEL.getForRarity(rarity) * pet.getAttributeHandler().getPetData().getAsLevel(rarity) / 100;
    }
}
