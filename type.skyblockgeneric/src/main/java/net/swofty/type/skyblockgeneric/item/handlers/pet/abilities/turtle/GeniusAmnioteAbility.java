package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.turtle;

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

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.TURTLE, minimumRarity = Rarity.EPIC, order = 1)
public final class GeniusAmnioteAbility implements PetAbility {
    private static final double DEFENSE_BASE = 1.0;
    private static final RarityValue<Double> DEFENSE_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.015, 0.015, 0.0, 0.0);
    private final Set<UUID> receivers = ConcurrentHashMap.newKeySet();
    private volatile long lastPulse;

    @Override
    public String getName() {
        return "Genius Amniote";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double value = DEFENSE_BASE + DEFENSE_PER_LEVEL.getForRarity(rarity) * level;

        return List.of(
                "<7>Grants <a>+" + decimalify(value, 2) + "% <stat:defense> <7>to",
                "<a>4 <7>players within <a>50 <7>blocks of you."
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
                .filter(player -> player != owner && player.getPosition().distance(owner.getPosition()) <= 50)
                .sorted(Comparator.comparingDouble(player -> player.getPosition().distanceSquared(owner.getPosition())))
                .limit(4)
                .toList();
        receivers.retainAll(nearby.stream().map(SkyBlockPlayer::getUuid).toList());
        ItemStatistics statistics = ItemStatistics.builder().withAdditivePercentage(ItemStatistic.DEFENSE,
                DEFENSE_BASE + DEFENSE_PER_LEVEL.getForRarity(event.rarity()) * event.level()).build();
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
