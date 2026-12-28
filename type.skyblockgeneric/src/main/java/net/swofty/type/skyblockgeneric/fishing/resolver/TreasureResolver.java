package net.swofty.type.skyblockgeneric.fishing.resolver;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootRoll;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.fishing.FishingService;
import net.swofty.type.skyblockgeneric.fishing.FishingStatistics;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.TreasureDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.TreasureRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.reforge.ReforgeBonuses;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TreasureResolver {
    private static final double JUNK_SINKER_TREASURE_CHANCE = 10;

    static Optional<CatchPayload> resolve(FishingContext context, FishingTableDefinition table) {
        boolean toJunk = context.sinker() != null && context.sinker().isBayouTreasureToJunk() && !table.junk().isEmpty();
        double chance = FishingStatistics.total(context, ItemStatistic.TREASURE_CHANCE)
            + (context.bait() == null ? 0 : context.bait().getTreasureChanceBonus())
            + (toJunk ? JUNK_SINKER_TREASURE_CHANCE : 0);
        double quality = FishingService.enchantmentLevel(context.rod(), EnchantmentType.BLESSING) * 2
            + (context.bait() == null ? 0 : context.bait().getTreasureQualityBonus());

        RandomGenerator random = RandomGenerator.getDefault();
        if (random.nextDouble() * 100 >= chance) return Optional.empty();
        if (toJunk) return pick(untiered(table.junk()), TreasureTier.GOOD, random);

        List<TreasureDefinition> treasures = TreasureRegistry.getTreasures(table.id());
        return pick(treasures.isEmpty() ? untiered(table.treasures()) : treasures, TreasureTier.roll(quality,
            ReforgeBonuses.has(context.rod(), "Lucky") ? 1.07 : 1, random), random);
    }

    private static List<TreasureDefinition> untiered(List<FishingTableDefinition.LootEntry> entries) {
        return entries.stream().map(entry -> new TreasureDefinition(TreasureTier.GOOD, entry.itemId(), entry.chance(),
            entry.amount(), entry.amount(), entry.skillXp())).toList();
    }

    /** Falls back to the next lower tier when there is nothing in the rolled one. */
    static Optional<CatchPayload> pick(List<TreasureDefinition> treasures, TreasureTier rolled, RandomGenerator random) {
        for (int ordinal = rolled.ordinal(); ordinal >= 0; ordinal--) {
            TreasureTier tier = TreasureTier.values()[ordinal];
            List<LootEntry<Void, TreasureDefinition>> entries = treasures.stream()
                .filter(treasure -> treasure.tier() == tier)
                .map(treasure -> new LootEntry<Void, TreasureDefinition>(
                    key("treasure/" + treasure.itemId().toLowerCase()), treasure, treasure.weight()))
                .toList();
            Optional<CatchPayload> caught = new LootTable<Void, TreasureDefinition>(key("treasure"), List.of(
                new LootPool<>(key("treasure"), LootPool.Mode.WEIGHTED, entries)
            )).roll(null, random).stream().map(LootRoll::value).findFirst().map(treasure -> payload(treasure, random));
            if (caught.isPresent()) return caught;
        }
        return Optional.empty();
    }

    private static CatchPayload payload(TreasureDefinition treasure, RandomGenerator random) {
        int amount = random.nextInt(treasure.amount(), treasure.maxAmount() + 1);
        return TreasureDefinition.COINS.equals(treasure.itemId())
            ? new CatchPayload.Coins(amount, treasure.skillXp(), treasure.tier())
            : new CatchPayload.Item(treasure.itemId(), amount, treasure.skillXp(), treasure.tier());
    }

    private static Key key(String value) {
        return Key.key("skyblock", "fishing/" + value);
    }
}
