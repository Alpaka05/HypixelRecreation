package net.swofty.type.skyblockgeneric.fishing.trophy;

import lombok.experimental.UtilityClass;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootRoll;
import net.swofty.commons.loot.LootTable;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.ToDoubleFunction;

@UtilityClass
public class TrophyFishRolls {
    private static final double MAX_TROPHY_CHANCE = 150;
    private static final int GOLD_PITY_CATCHES = 100;
    private static final int DIAMOND_PITY_CATCHES = 600;

    public record TrophyCatch(TrophyFishDefinition fish, TrophyTier tier) {
    }

    public static Optional<TrophyCatch> roll(List<TrophyFishDefinition> fish, TrophyConditions conditions,
                                             DatapointTrophyFish.TrophyFishData data, double trophyChance, Supplier<TrophyTier> tier) {
        return roll(fish, conditions, data, trophyChance, tier, _ -> 1);
    }

    public static Optional<TrophyCatch> roll(List<TrophyFishDefinition> fish, TrophyConditions conditions,
                                             DatapointTrophyFish.TrophyFishData data, double trophyChance, Supplier<TrophyTier> tier,
                                             ToDoubleFunction<TrophyFishDefinition> fishMultiplier) {
        double multiplier = 1 + Math.min(MAX_TROPHY_CHANCE, trophyChance) / 100;
        List<TrophyFishDefinition> catchable = fish.stream()
                .filter(conditions::allow)
                .sorted(Comparator.comparingDouble(conditions::baseChance).thenComparing(TrophyFishDefinition::displayName))
                .toList();
        List<LootEntry<Void, TrophyFishDefinition>> entries = catchable.stream()
                .map(entry -> new LootEntry<Void, TrophyFishDefinition>(key("trophy/" + entry.id()), entry,
                        Math.clamp(conditions.baseChance(entry) * multiplier * fishMultiplier.applyAsDouble(entry) / 100, 0, 1)))
                .toList();
        return firstSuccess("trophy_fish", entries).map(caught ->
                pity(catchable, data).orElseGet(() -> new TrophyCatch(caught, tier.get())));
    }

    public static Optional<TrophyCatch> pity(List<TrophyFishDefinition> catchable, DatapointTrophyFish.TrophyFishData data) {
        return pity(catchable, data, TrophyTier.DIAMOND, DIAMOND_PITY_CATCHES)
                .or(() -> pity(catchable, data, TrophyTier.GOLD, GOLD_PITY_CATCHES));
    }

    private static Optional<TrophyCatch> pity(List<TrophyFishDefinition> catchable, DatapointTrophyFish.TrophyFishData data,
                                              TrophyTier tier, int catches) {
        return catchable.stream()
                .filter(fish -> data.getProgress(fish.id()).getTotalCatches() >= catches)
                .filter(fish -> !data.getProgress(fish.id()).hasTier(tier.name()))
                .findFirst()
                .map(fish -> new TrophyCatch(fish, tier));
    }

    public static double tierChance(TrophyTier tier, int charmLevel) {
        double charm = 1 + charmLevel * 0.02;
        return switch (tier) {
            case DIAMOND -> 0.002 * charm;
            case GOLD -> 0.02 * charm;
            case SILVER -> 0.25 * charm;
            case BRONZE -> 1;
        };
    }

    public static TrophyTier rollTier(SkyBlockPlayer player, int charmLevel) {
        List<LootEntry<Void, TrophyTier>> entries = List.of(TrophyTier.values()).reversed().stream()
                .map(tier -> new LootEntry<Void, TrophyTier>(key("tier/" + tier.name()), tier,
                        player.getPetData().dispatch(new PetEvent.TrophyTierChance(
                                player, null, tier, tierChance(tier, charmLevel))).chance()
                                * EssencePerk.trophyTierMultiplier(player, tier)))
                .toList();
        return firstSuccess("trophy_tier", entries).orElse(TrophyTier.BRONZE);
    }

    private static <T> Optional<T> firstSuccess(String id, List<LootEntry<Void, T>> entries) {
        return new LootTable<Void, T>(key(id), List.of(new LootPool<>(key(id), LootPool.Mode.FIRST_SUCCESS, entries)))
                .roll(null).stream().map(LootRoll::value).findFirst();
    }

    private static Key key(String value) {
        return Key.key("skyblock", "fishing/" + value.toLowerCase());
    }
}
