package net.swofty.type.skyblockgeneric.fishing.resolver;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.kyori.adventure.key.Key;
import net.swofty.commons.loot.LootEntry;
import net.swofty.commons.loot.LootPool;
import net.swofty.commons.loot.LootRoll;
import net.swofty.commons.loot.LootTable;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.FishingStatistics;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.fishing.tag.FishingTag;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.random.RandomGenerator;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FishingLootResolver {

    private static final CatchPayload DEFAULT_CATCH =
        new CatchPayload.Item("RAW_FISH", 1, 5.0D, false);
    private static final List<String> LUCKY_CATEGORIES = List.of("SPOOKY", "SHARK", "HOTSPOT");
    private static final double LUCKY_CATEGORY_CHANCE = 15;

    public static CatchPayload resolve(FishingContext context) {
        return resolve(context, RandomGenerator.getDefault());
    }

    static CatchPayload resolve(FishingContext context, RandomGenerator random) {
        Optional<CatchPayload> questCatch = tryResolveQuestCatch(context);
        if (questCatch.isPresent()) {
            return questCatch.get();
        }

        if (context.hook() == null || !context.hook().isTreasureOnly()) {
            Optional<CatchPayload> creatureOrTrophy = tryResolveSeaCreature(context, random)
                .or(() -> tryResolveTrophyFish(context));
            if (creatureOrTrophy.isPresent()) {
                return creatureOrTrophy.get();
            }
        }
        return resolveItem(context, random);
    }

    private static Optional<CatchPayload> tryResolveTrophyFish(FishingContext context) {
        if (context.medium() != FishingMedium.LAVA) {
            return Optional.empty();
        }

        double bonus = getTotalStatistic(context, ItemStatistic.TROPHY_FISH_CHANCE);
        if (context.bait() != null) {
            bonus += context.bait().getTrophyFishChanceBonus();
        }

        List<TrophyFishDefinition> eligible = new ArrayList<>();
        for (TrophyFishDefinition definition : FishingRegistry.getTrophyFish()) {
            if (!isEligibleForTrophyFish(context, definition)) {
                continue;
            }
            eligible.add(definition);
        }

        eligible.sort(Comparator.comparingDouble(TrophyFishDefinition::catchChance).thenComparing(TrophyFishDefinition::id));
        double trophyBonus = bonus;
        List<LootEntry<FishingContext, TrophyFishDefinition>> entries = eligible.stream()
                .map(definition -> new LootEntry<FishingContext, TrophyFishDefinition>(key("trophy/" + definition.id()), definition,
                        effectiveTrophyChance(context, definition, trophyBonus) / 100D))
                .toList();
        Optional<TrophyFishDefinition> selected = new LootTable<FishingContext, TrophyFishDefinition>(
                key("trophy_fish"), List.of(new LootPool<>(key("species"), LootPool.Mode.FIRST_SUCCESS, entries)))
                .roll(context).stream().map(LootRoll::value).findFirst();
        if (selected.isEmpty()) return Optional.empty();

        TrophyFishDefinition definition = selected.get();
        TrophyTier tier = rollTrophyTier(context, definition);
        String itemId = switch (tier) {
            case DIAMOND -> definition.diamondItemId();
            case GOLD -> definition.goldItemId();
            case SILVER -> definition.silverItemId();
            case BRONZE -> definition.bronzeItemId();
        };
        return itemId == null ? Optional.empty()
                : Optional.of(new CatchPayload.TrophyFish(definition.id(), tier, itemId, 300.0D));
    }

    private static boolean isEligibleForTrophyFish(FishingContext context, TrophyFishDefinition definition) {
        if (!definition.regions().isEmpty() && (context.regionId() == null || !definition.regions().contains(context.regionId()))) {
            return false;
        }
        if (context.player().getSkills().getCurrentLevel(net.swofty.type.skyblockgeneric.skill.SkillCategories.FISHING) < definition.requiredFishingLevel()) {
            return false;
        }
        if (context.castDurationMs() < definition.minimumCastTimeMs()) {
            return false;
        }
        if (definition.requiredRodId() != null && !definition.requiredRodId().equals(context.rod().getAttributeHandler().getPotentialType().name())) {
            return false;
        }
        if (definition.requiredBaitId() != null && (context.bait() == null || !definition.requiredBaitId().equals(context.bait().getItemId()))) {
            return false;
        }
        if (definition.requiresStarterRodWithoutEnchantments()
            && (!"STARTER_LAVA_ROD".equals(context.rod().getAttributeHandler().getPotentialType().name())
            || context.rod().getAttributeHandler().getEnchantments().findAny().isPresent())) {
            return false;
        }
        if (definition.minimumMana() != null && context.player().getMaxMana() < definition.minimumMana()) {
            return false;
        }
        if (definition.minimumBobberDepth() != null && context.player().getPosition().y() - context.hookPosition().y() < definition.minimumBobberDepth()) {
            return false;
        }
        if (definition.maximumPlayerDistance() != null && context.player().getPosition().distance(context.hookPosition()) > definition.maximumPlayerDistance()) {
            return false;
        }
        return true;
    }

    private static double effectiveTrophyChance(FishingContext context, TrophyFishDefinition definition, double bonus) {
        if (!definition.specialGoldenFish()) {
            if ("MANA_RAY".equals(definition.id())) {
                return (context.player().getMaxMana() / 1000.0D) * (1.0D + bonus / 100.0D);
            }
            return definition.catchChance() * (1.0D + bonus / 100.0D);
        }
        long duration = context.castDurationMs();
        if (duration < 480_000L) {
            return 0.0D;
        }
        return Math.min(100.0D, ((duration - 480_000L) / 240_000.0D) * 100.0D);
    }

    private static Optional<CatchPayload> tryResolveQuestCatch(FishingContext context) {
        if (context.medium() != FishingMedium.WATER) return Optional.empty();
        if (context.regionId() == null) return Optional.empty();
        if (!"FISHING_OUTPOST".equals(context.regionId()) && !"FISHERMANS_HUT".equals(context.regionId())) {
            return Optional.empty();
        }
        if (!context.player().getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_FISHERWOMAN_ENID)) {
            return Optional.empty();
        }
        if (context.player().getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_UNLOCKED_SHIP)) {
            return Optional.empty();
        }
        if (context.player().getShipState().getEngine() != null) return Optional.empty();
        if (context.player().countItem(ItemType.RUSTY_SHIP_ENGINE) > 0) return Optional.empty();
        if (!rollChance("quest_engine", 1.0D)) return Optional.empty();

        return Optional.of(new CatchPayload.Quest(
            ItemType.RUSTY_SHIP_ENGINE.name(),
            1,
            15.0D,
            "You fished up a Rusty Ship Engine!"
        ));
    }

    private static TrophyTier rollTrophyTier(FishingContext context, TrophyFishDefinition definition) {
        var progress = context.player().getTrophyFishData().getProgress(definition.id());
        if (progress.getTotalCatches() + 1 >= 600 && !progress.hasTier(TrophyTier.DIAMOND.name())) {
            return TrophyTier.DIAMOND;
        }
        if (progress.getTotalCatches() + 1 >= 100 && !progress.hasTier(TrophyTier.GOLD.name())) {
            return TrophyTier.GOLD;
        }

        double charmBonus = 0.0D;
        var charm = context.rod().getAttributeHandler().getEnchantment(net.swofty.type.skyblockgeneric.enchantment.EnchantmentType.CHARM);
        if (charm != null) {
            charmBonus = charm.level() * 2.0D;
        }

        double multiplier = 1 + charmBonus / 100D;
        List<LootEntry<FishingContext, TrophyTier>> entries = List.of(
                new LootEntry<>(key("tier/diamond"), TrophyTier.DIAMOND, 0.002D * multiplier),
                new LootEntry<>(key("tier/gold"), TrophyTier.GOLD, 0.02D * multiplier),
                new LootEntry<>(key("tier/silver"), TrophyTier.SILVER, 0.25D * multiplier),
                new LootEntry<>(key("tier/bronze"), TrophyTier.BRONZE, 1)
        );
        return new LootTable<FishingContext, TrophyTier>(key("trophy_tier"), List.of(
                new LootPool<>(key("tier"), LootPool.Mode.FIRST_SUCCESS, entries)
        )).roll(context).getFirst().value();
    }

    private static Optional<CatchPayload> tryResolveSeaCreature(FishingContext context, RandomGenerator random) {
        double chance = FishingStatistics.seaCreatureChance(
            getTotalStatistic(context, ItemStatistic.SEA_CREATURE_CHANCE), context.serverType());
        if (!succeeds(chance, random)) return Optional.empty();

        List<FishingTableDefinition.SeaCreatureRoll> rolls = findTable(context)
            .map(FishingTableDefinition::seaCreatures).orElse(List.of());
        if (rolls.isEmpty()) return Optional.empty();

        int fishingLevel = context.player().getSkills().getCurrentLevel(SkillCategories.FISHING);
        List<SeaCreatureCandidate> candidates = new ArrayList<>();
        for (FishingTableDefinition.SeaCreatureRoll roll : rolls) {
            SeaCreatureDefinition definition = FishingRegistry.getSeaCreature(roll.seaCreatureId());
            if (definition == null || fishingLevel < definition.requiredFishingLevel() || !definition.isAvailable(context)) {
                continue;
            }
            candidates.add(new SeaCreatureCandidate(definition, roll.chance()));
        }

        return pickSeaCreature(candidates, tagBonuses(context), random).map(definition -> {
            CatchPayload.SeaCreature payload = new CatchPayload.SeaCreature(definition.id(), definition.skillXp());
            return rollDoubleHook(context, random) ? payload.withDoubleHook() : payload;
        });
    }

    /**
     * Spooky, Shark and Hotspot creatures only enter the pool when their category is rolled, and then replace the
     * regular creatures. Every other tag bonus multiplies the weight of the creatures carrying that tag.
     */
    static Optional<SeaCreatureDefinition> pickSeaCreature(List<SeaCreatureCandidate> candidates,
                                                           List<Map<String, Double>> tagBonuses, RandomGenerator random) {
        String category = null;
        for (String lucky : LUCKY_CATEGORIES) {
            if (candidates.stream().noneMatch(candidate -> candidate.hasTag(lucky))) continue;
            double bonus = tagBonuses.stream().mapToDouble(bonuses -> bonuses.getOrDefault(lucky, 0.0D)).sum();
            if (succeeds(LUCKY_CATEGORY_CHANCE + bonus, random)) {
                category = lucky;
                break;
            }
        }

        String chosen = category;
        List<LootEntry<Void, SeaCreatureDefinition>> entries = candidates.stream()
            .filter(candidate -> chosen == null
                ? LUCKY_CATEGORIES.stream().noneMatch(candidate::hasTag)
                : candidate.hasTag(chosen))
            .map(candidate -> new LootEntry<Void, SeaCreatureDefinition>(key("sea_creature/" + candidate.definition().id()),
                candidate.definition(), candidate.weight(tagBonuses)))
            .toList();
        return new LootTable<Void, SeaCreatureDefinition>(key("sea_creatures"), List.of(
            new LootPool<>(key("creatures"), LootPool.Mode.WEIGHTED, entries)
        )).roll(null, random).stream().map(LootRoll::value).findFirst();
    }

    record SeaCreatureCandidate(SeaCreatureDefinition definition, double baseWeight) {
        boolean hasTag(String id) {
            return definition.tags().stream().anyMatch(tag -> tag.id().equals(id));
        }

        double weight(List<Map<String, Double>> tagBonuses) {
            double weight = baseWeight;
            for (Map<String, Double> bonuses : tagBonuses) {
                for (FishingTag tag : definition.tags()) {
                    if (LUCKY_CATEGORIES.contains(tag.id())) continue;
                    weight *= 1 + bonuses.getOrDefault(tag.id(), 0.0D) / 100D;
                }
            }
            return weight;
        }
    }

    private static CatchPayload resolveItem(FishingContext context, RandomGenerator random) {
        Optional<FishingTableDefinition> tableOpt = findTable(context);
        if (tableOpt.isEmpty()) return DEFAULT_CATCH;
        FishingTableDefinition table = tableOpt.get();

        boolean treasureToJunk = context.sinker() != null && context.sinker().isBayouTreasureToJunk() && !table.junk().isEmpty();
        double treasureChance = getTotalStatistic(context, ItemStatistic.TREASURE_CHANCE);
        double treasureQuality = 0;
        if (context.bait() != null) {
            treasureChance += context.bait().getTreasureChanceBonus();
            treasureQuality += context.bait().getTreasureQualityBonus();
        }
        if (treasureToJunk) {
            treasureChance += 10.0D;
        }
        var blessing = context.rod().getAttributeHandler().getEnchantment(EnchantmentType.BLESSING);
        if (blessing != null) {
            treasureQuality += blessing.level() * 2.0D;
        }

        if (succeeds(treasureChance, random)) {
            Optional<CatchPayload> treasure = treasureToJunk
                ? pick(table.junk(), null, random)
                : pickTreasure(table.treasures(), TreasureTier.roll(treasureQuality, random), random);
            if (treasure.isPresent()) return treasure.get();
        }
        return pick(table.items(), null, random).orElse(DEFAULT_CATCH);
    }

    /** Falls back to the next lower tier when a table has nothing in the rolled one. */
    static Optional<CatchPayload> pickTreasure(List<FishingTableDefinition.LootEntry> treasures, TreasureTier rolled,
                                               RandomGenerator random) {
        for (int ordinal = rolled.ordinal(); ordinal >= 0; ordinal--) {
            TreasureTier tier = TreasureTier.values()[ordinal];
            Optional<CatchPayload> treasure = pick(
                treasures.stream().filter(entry -> entry.tier() == tier).toList(), tier, random);
            if (treasure.isPresent()) return treasure;
        }
        return Optional.empty();
    }

    private static Optional<CatchPayload> pick(List<FishingTableDefinition.LootEntry> pool, @Nullable TreasureTier tier,
                                               RandomGenerator random) {
        List<LootEntry<Void, FishingTableDefinition.LootEntry>> entries = pool.stream()
            .map(entry -> new LootEntry<Void, FishingTableDefinition.LootEntry>(key("item/" + entry.itemId()), entry, entry.chance()))
            .toList();
        return new LootTable<Void, FishingTableDefinition.LootEntry>(key("items"), List.of(
            new LootPool<>(key("items"), LootPool.Mode.WEIGHTED, entries)
        )).roll(null, random).stream().map(LootRoll::value).findFirst().map(entry -> {
            int amount = random.nextInt(entry.amount(), entry.maxAmount() + 1);
            return FishingTableDefinition.LootEntry.COINS.equals(entry.itemId())
                ? new CatchPayload.Coins(amount, entry.skillXp(), tier == null ? TreasureTier.GOOD : tier)
                : new CatchPayload.Item(entry.itemId(), amount, entry.skillXp(), tier);
        });
    }

    private static Optional<FishingTableDefinition> findTable(FishingContext context) {
        return selectTable(FishingRegistry.getTables(), context.medium(), context.regionId(),
            context.serverType() == null ? null : context.serverType().skyblockName());
    }

    /** The most specific table wins: the exact region, then the whole island, then a table without regions. */
    static Optional<FishingTableDefinition> selectTable(List<FishingTableDefinition> tables, FishingMedium medium,
                                                        @Nullable String regionId, @Nullable String island) {
        List<FishingTableDefinition> matching = tables.stream()
            .filter(table -> table.mediums().isEmpty() || table.mediums().contains(medium))
            .toList();
        return matching.stream().filter(table -> regionId != null && table.regions().contains(regionId)).findFirst()
            .or(() -> matching.stream().filter(table -> island != null && table.regions().contains(island)).findFirst())
            .or(() -> matching.stream().filter(table -> table.regions().isEmpty()).findFirst());
    }

    private static boolean rollDoubleHook(FishingContext context, RandomGenerator random) {
        double chance = getTotalStatistic(context, ItemStatistic.DOUBLE_HOOK_CHANCE);
        if (context.bait() != null) {
            chance += context.bait().getDoubleHookChanceBonus();
        }
        return succeeds(chance, random);
    }

    private static boolean succeeds(double percent, RandomGenerator random) {
        return random.nextDouble() * 100 < percent;
    }

    private static boolean rollChance(String id, double percent) {
        return LootTable.rollSingle(key(id), Boolean.TRUE,
                Math.clamp(percent / 100D, 0, 1)).isPresent();
    }

    private static Key key(String value) {
        return Key.key("skyblock", "fishing/" + value.toLowerCase());
    }

    private static double getTotalStatistic(FishingContext context, ItemStatistic statistic) {
        return FishingStatistics.uncapped(FishingStatistics.collect(
            context.player(), context.rod(), context.bait(), context.hotspotBuffs()), statistic);
    }

    private static List<Map<String, Double>> tagBonuses(FishingContext context) {
        List<Map<String, Double>> bonuses = new ArrayList<>();
        if (context.hook() != null) bonuses.add(context.hook().getTagBonuses());
        if (context.line() != null) bonuses.add(context.line().getTagBonuses());
        if (context.sinker() != null) bonuses.add(context.sinker().getTagBonuses());
        if (context.bait() != null) bonuses.add(context.bait().getTagBonuses());
        return bonuses;
    }
}
