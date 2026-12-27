package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.parrot;

import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.PARROT, minimumRarity = Rarity.LEGENDARY, order = 2)
public final class BirdDiscourseAbility implements PetAbility {
    private static final RarityValue<Double> STRENGTH_BASE =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 5.0, 0.0, 0.0);
    private static final RarityValue<Double> STRENGTH_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.25, 0.0, 0.0);
    private final Set<UUID> receivers = ConcurrentHashMap.newKeySet();
    private volatile long lastPulse;

    @Override
    public String getName() {
        return "Bird Discourse";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        String strength = decimalify(STRENGTH_BASE.getForRarity(rarity)
                + STRENGTH_PER_LEVEL.getForRarity(rarity) * level, 2);

        return List.of(
                "<7>Gives <c>+" + strength + " <stat:strength> <7>to",
                "<7>players within <a>20 <7>blocks <8>(doesn't",
                "<8>stack)<7>."
        );
    }

    @PetEventHandler
    public void onPulse(PetEvent.Pulse event) {
        SkyBlockPlayer owner = event.player();
        SkyBlockItem pet = event.pet();
        lastPulse = System.currentTimeMillis();
        List<SkyBlockPlayer> nearby = owner.getInstance().getPlayers().stream()
                .filter(SkyBlockPlayer.class::isInstance)
                .map(SkyBlockPlayer.class::cast)
                .filter(player -> player.getPosition().distance(owner.getPosition()) <= 20)
                .toList();
        receivers.retainAll(nearby.stream().map(SkyBlockPlayer::getUuid).toList());
        ItemStatistics statistics = ItemStatistics.builder().withBase(ItemStatistic.STRENGTH,
                STRENGTH_BASE.getForRarity(event.rarity()) + STRENGTH_PER_LEVEL.getForRarity(event.rarity()) * event.level()).build();
        for (SkyBlockPlayer receiver : nearby) {
            if (!receivers.add(receiver.getUuid())) continue;
            receiver.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                    .withStatistics(_ -> statistics)
                    .withExpiry(player -> receivers.contains(player.getUuid())
                            && owner.getPetData().isActive(pet)
                            && System.currentTimeMillis() - lastPulse < 3000)
                    .build());
        }
    }
}
