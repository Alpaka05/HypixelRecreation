package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.golden_dragon;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.darkauction.Greed;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.GOLDEN_DRAGON, minimumRarity = Rarity.LEGENDARY, order = 0)
public final class GoldPowerAbility implements PetAbility {
    private static final RarityValue<Double> POTENCY_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.05, 0.0, 0.0);

    @Override
    public String getName() {
        return "Gold's Power";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String potency = decimalify(potency(rarity, level), 2);

        return List.of(
                "<7>Increase the potency of <6>Midas' Sword <7>and",
                "<6>Midas Staff's <5>Greed Ability <7>by <a>" + potency + "%<7>."
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, Rarity rarity, int level) {
        SkyBlockItem weapon = new SkyBlockItem(player.getItemInMainHand());
        ItemType type = weapon.getAttributeHandler().getPotentialType();
        if (type != ItemType.MIDAS_SWORD && type != ItemType.STARRED_MIDAS_SWORD) return ItemStatistics.empty();
        double extra = Greed.bonus(weapon.getAttributeHandler().getDarkAuctionPrice(), type == ItemType.STARRED_MIDAS_SWORD)
                * potency(rarity, level) / 100;
        return ItemStatistics.builder().withBase(ItemStatistic.DAMAGE, extra).withBase(ItemStatistic.STRENGTH, extra).build();
    }

    /** What the ability damage bonus of a Midas Staff is multiplied with. */
    public static double staffMultiplier(SkyBlockPlayer player) {
        SkyBlockItem pet = player.getPetData().getEnabledPet();
        if (pet == null || player.getPetData().getAbilities(pet).stream().noneMatch(GoldPowerAbility.class::isInstance)) return 1;
        Rarity rarity = pet.getAttributeHandler().getRarity();
        return 1 + potency(rarity, pet.getAttributeHandler().getPetData().getAsLevel(rarity)) / 100;
    }

    private static double potency(Rarity rarity, int level) {
        return 5 + POTENCY_PER_LEVEL.getForRarity(rarity) * level;
    }
}
