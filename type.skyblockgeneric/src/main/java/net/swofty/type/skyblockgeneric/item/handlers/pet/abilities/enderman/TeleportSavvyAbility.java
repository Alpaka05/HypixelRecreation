package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.enderman;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.Arrays;
import java.util.List;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.ENDERMAN, minimumRarity = Rarity.RARE)
public final class TeleportSavvyAbility implements PetAbility {
    private static final RarityValue<Double> PER_LEVEL = new RarityValue<>(0.0, 0.0, 0.4, 0.5, 0.5, 0.5, 0.0);
    private static final long DURATION_MILLIS = 5000;
    private volatile long activeUntil;

    @Override
    public String getName() {
        return "Teleport Savvy";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = PER_LEVEL.getForRarity(rarity) * level;

        return Arrays.asList(
                "<7>Buffs the Transmission abilities, granting",
                "<a>" + decimalify(value, 1) + " <7>weapon damage for 5s on use"
        );
    }

    @Override
    public ItemStatistics getStatistics(SkyBlockPlayer player, Rarity rarity, int level) {
        if (!(System.currentTimeMillis() < activeUntil)) return ItemStatistics.empty();
        return ItemStatistics.builder()
                .withBase(ItemStatistic.DAMAGE, PER_LEVEL.getForRarity(rarity) * level)
                .build();
    }

    @PetEventHandler
    public void onAbilityCast(PetEvent.AbilityCast event) {
        if (event.ability().getId().endsWith("_TRANSMISSION")) activeUntil = System.currentTimeMillis() + DURATION_MILLIS;
    }
}
