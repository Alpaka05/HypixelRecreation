package net.swofty.type.skyblockgeneric.item.handlers.pet.abilities.tarantula;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Player;
import net.minestom.server.instance.Instance;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.item.handlers.pet.PetHandler;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbility;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetAbilityRegistration;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEventHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.TemporaryConditionalStatistic;
import net.swofty.type.skyblockgeneric.utility.RarityValue;

import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedDeque;

import static net.swofty.commons.StringUtility.decimalify;

@PetAbilityRegistration(pet = PetHandler.TARANTULA, minimumRarity = Rarity.MYTHIC, order = 3)
public final class WebBattlefieldAbility implements PetAbility {
    private static final RarityValue<Double> STRENGTH_PER_LEVEL =
            new RarityValue<>(0.0, 0.0, 0.0, 0.0, 0.0, 0.06, 0.0);
    private static final long DURATION_MILLIS = 40_000;
    private static final int MAX_STACKS = 10;
    private static final double RANGE = 20;
    private static final Map<UUID, Deque<Long>> STACKS = new ConcurrentHashMap<>();

    @Override
    public String getName() {
        return "Web Battlefield";
    }

    @Override
    public List<String> getDescription(Rarity rarity, int level) {
        double strength = STRENGTH_PER_LEVEL.getForRarity(rarity) * level;

        return List.of(
                "<7>Killing mobs grants <c>+" + decimalify(strength, 1) + " <stat:strength>",
                "<7>for <a>40s <7>to all players staying within",
                "<a>20 <7>blocks of where they died.",
                "<8>Stacks up to 10 times."
        );
    }

    @PetEventHandler
    public void onKill(PetEvent.KilledMob event) {
        Instance instance = event.player().getInstance();
        if (instance == null) return;
        Pos center = event.mob().getPosition();
        ItemStatistics statistics = ItemStatistics.builder()
                .withBase(ItemStatistic.STRENGTH, STRENGTH_PER_LEVEL.getForRarity(event.rarity()) * event.level())
                .build();
        long now = System.currentTimeMillis();
        long expiresAt = now + DURATION_MILLIS;
        for (Player nearby : instance.getPlayers()) {
            if (!(nearby instanceof SkyBlockPlayer receiver) || receiver.getPosition().distance(center) > RANGE) continue;
            Deque<Long> stacks = STACKS.computeIfAbsent(receiver.getUuid(), _ -> new ConcurrentLinkedDeque<>());
            stacks.removeIf(expiry -> expiry < now);
            if (stacks.size() >= MAX_STACKS) continue;
            stacks.add(expiresAt);
            receiver.getStatistics().boostStatistic(TemporaryConditionalStatistic.builder()
                    .withStatistics(player -> player.getInstance() == instance
                            && player.getPosition().distance(center) <= RANGE ? statistics : ItemStatistics.empty())
                    .withExpiry(_ -> System.currentTimeMillis() < expiresAt)
                    .build());
        }
    }
}
