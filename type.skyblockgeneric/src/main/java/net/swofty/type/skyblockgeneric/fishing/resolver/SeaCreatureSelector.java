package net.swofty.type.skyblockgeneric.fishing.resolver;

import net.swofty.type.skyblockgeneric.potion.Mixin;
import net.swofty.type.skyblockgeneric.potion.ActiveEffectService;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import net.swofty.type.skyblockgeneric.fishing.FishingContext;
import net.swofty.type.skyblockgeneric.fishing.item.FishingItemSupport;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.impl.ArmorSetContext;
import net.swofty.type.skyblockgeneric.item.upgrade.EssencePerk;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.ToDoubleFunction;

/**
 * Picks the sea creature of a catch the way Hypixel does: Sea Creature Chance decides whether there
 * is one, a lucky category (Spooky, Shark, Hotspot) may replace the pool of the island, and the
 * creature is drawn from that pool by weight.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SeaCreatureSelector {
    private static final Set<String> TRACKED_RARITIES = Set.of("LEGENDARY", "MYTHIC");
    private static final List<ArmorSetRegistry> PEACE_TREATY_SETS = List.of(
            ArmorSetRegistry.BRONZE_HUNTER, ArmorSetRegistry.SILVER_HUNTER,
            ArmorSetRegistry.GOLD_HUNTER, ArmorSetRegistry.DIAMOND_HUNTER);

    enum LuckyCategory {
        SPOOKY(75D),
        SHARK(80D),
        HOTSPOT(85D);

        private static final double BASE_CHANCE = 15D;
        private final double maximumChance;

        LuckyCategory(double maximumChance) {
            this.maximumChance = maximumChance;
        }

        double chance(double bonus) {
            return Math.min(maximumChance, BASE_CHANCE + bonus);
        }
    }

    static Optional<SeaCreatureDefinition> select(FishingContext context, FishingTableDefinition table) {
        if (context.hook() != null && context.hook().isTreasureOnly()) return Optional.empty();
        Set<ItemType> wornItems = ArmorSetContext.getWornItems(context.player());
        if (hasPeaceTreaty(wornItems)) return Optional.empty();
        if (!roll(seaCreatureChance(context))) return Optional.empty();

        Map<SeaCreatureDefinition, Double> candidates = pool(context, table, wornItems);
        candidates.keySet().removeIf(definition -> !isCatchable(context, definition));
        for (SeaCreatureDefinition definition : FishingRegistry.getSeaCreatures()) {
            if (definition.fixedChance() > 0 && isCatchable(context, definition)) candidates.put(definition, 0D);
        }
        if (candidates.isEmpty()) return Optional.empty();

        if (!SeaCreatureSpawner.hasRoomFor(context.player())) {
            context.player().sendMessage("<c>There is not enough space for another Sea Creature! Kill some to make space for new ones!");
            return Optional.empty();
        }

        double tracking = context.player().getStatistics().allStatistics().getOverall(ItemStatistic.TRACKING);
        Map<SeaCreatureDefinition, Double> weights = effectiveWeights(candidates,
                definition -> weightMultiplier(definition, tagBonuses(context), tracking, wornItems.contains(ItemType.SQUID_HAT))
                        * (definition.id().equals("REINDRAKE") ? EssencePerk.DRAKE_PIPER.getMultiplier(context.player()) : 1));
        return pick(weights, ThreadLocalRandom.current().nextDouble());
    }

    private static boolean isCatchable(FishingContext context, SeaCreatureDefinition definition) {
        int level = context.player().getSkills().getCurrentLevel(SkillCategories.FISHING);
        return level >= definition.requiredFishingLevel()
                && SeaCreatureSpawner.canSpawn(definition.id())
                && definition.isAvailable(context);
    }

    private static Map<SeaCreatureDefinition, Double> pool(FishingContext context, FishingTableDefinition table,
                                                          Set<ItemType> wornItems) {
        List<Map<SeaCreatureDefinition, Double>> luckyPools = new ArrayList<>();
        for (LuckyCategory category : LuckyCategory.values()) {
            if (category == LuckyCategory.HOTSPOT && !context.hotspotActive()) continue;
            if (!roll(category.chance(categoryBonus(context, category, wornItems)))) continue;
            Map<SeaCreatureDefinition, Double> pool = new LinkedHashMap<>();
            for (SeaCreatureDefinition definition : FishingRegistry.getSeaCreatures()) {
                if (definition.hasTag(category.name()) && isCatchable(context, definition)) {
                    pool.put(definition, definition.weight());
                }
            }
            if (!pool.isEmpty()) luckyPools.add(pool);
        }
        if (!luckyPools.isEmpty()) {
            return luckyPools.get(ThreadLocalRandom.current().nextInt(luckyPools.size()));
        }

        Map<SeaCreatureDefinition, Double> pool = new LinkedHashMap<>();
        for (FishingTableDefinition.SeaCreatureRoll roll : table.seaCreatures()) {
            SeaCreatureDefinition definition = FishingRegistry.getSeaCreature(roll.seaCreatureId());
            if (definition != null) pool.put(definition, roll.chance());
        }
        return pool;
    }

    private static double categoryBonus(FishingContext context, LuckyCategory category, Set<ItemType> wornItems) {
        double bonus = tagBonuses(context).stream()
                .mapToDouble(bonuses -> bonuses.getOrDefault(category.name(), 0D)).sum();
        if (category == LuckyCategory.HOTSPOT && ActiveEffectService.hasMixin(context.player(), Mixin.HOTSPOT_TONIC)) {
            bonus += Mixin.HOTSPOT_CREATURE_CHANCE;
        }
        return category == LuckyCategory.SHARK
                ? bonus + festivalFisherBonus(ArmorSetRegistry.SHARK_SCALE.getWornPieceCount(wornItems))
                : bonus;
    }

    /** Shark Scale Armor's Festival Fisher: +10% with two pieces, +20% with more. */
    static double festivalFisherBonus(int wornPieces) {
        return wornPieces < 2 ? 0D : wornPieces == 2 ? 10D : 20D;
    }

    private static boolean hasPeaceTreaty(Set<ItemType> wornItems) {
        return PEACE_TREATY_SETS.stream().anyMatch(set -> set.getWornPieceCount(wornItems) >= 2);
    }

    private static List<Map<String, Double>> tagBonuses(FishingContext context) {
        List<Map<String, Double>> bonuses = new ArrayList<>();
        if (context.hook() != null) bonuses.add(context.hook().getTagBonuses());
        if (context.line() != null) bonuses.add(context.line().getTagBonuses());
        if (context.sinker() != null) bonuses.add(context.sinker().getTagBonuses());
        if (context.bait() != null) bonuses.add(context.bait().getTagBonuses());
        return bonuses;
    }

    private static double seaCreatureChance(FishingContext context) {
        double chance = context.player().getStatistics().allStatistics().getOverall(ItemStatistic.SEA_CREATURE_CHANCE)
                + FishingRodPartService.getStatistics(context.rod()).getOverall(ItemStatistic.SEA_CREATURE_CHANCE)
                + context.hotspotBuffs().getOverall(ItemStatistic.SEA_CREATURE_CHANCE);
        SkyBlockItem bait = context.bait() == null ? null : FishingItemSupport.getItem(context.bait().getItemId());
        if (bait != null) {
            chance += bait.getAttributeHandler().getStatistics().getOverall(ItemStatistic.SEA_CREATURE_CHANCE);
        }
        return chance;
    }

    /**
     * Rarity bonuses of hooks and baits multiply with each other. For legendary and mythic creatures
     * they are Tracking, which adds up with the player's own.
     */
    static double weightMultiplier(SeaCreatureDefinition definition, List<Map<String, Double>> bonuses,
                                   double tracking, boolean wearsSquidHat) {
        double multiplier = 1D;
        double totalTracking = tracking;
        boolean tracked = false;
        for (String rarity : List.of("COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC")) {
            if (!definition.hasTag(rarity)) continue;
            tracked = TRACKED_RARITIES.contains(rarity);
            for (Map<String, Double> source : bonuses) {
                double bonus = source.getOrDefault(rarity, 0D);
                if (tracked) totalTracking += bonus;
                else multiplier *= 1D + bonus / 100D;
            }
        }
        if (tracked) multiplier *= 1D + totalTracking / 100D;
        if (wearsSquidHat && (definition.id().equals("SQUID") || definition.id().equals("INKLING"))) multiplier *= 2D;
        return multiplier;
    }

    /** Creatures with a fixed chance get the weight that makes up exactly that share of the pool. */
    static Map<SeaCreatureDefinition, Double> effectiveWeights(Map<SeaCreatureDefinition, Double> candidates,
                                                               ToDoubleFunction<SeaCreatureDefinition> multiplier) {
        Map<SeaCreatureDefinition, Double> weights = new LinkedHashMap<>();
        double weighted = 0D;
        double fixedShare = 0D;
        for (Map.Entry<SeaCreatureDefinition, Double> candidate : candidates.entrySet()) {
            SeaCreatureDefinition definition = candidate.getKey();
            if (definition.fixedChance() > 0) {
                fixedShare += definition.fixedChance() / 100D * multiplier.applyAsDouble(definition);
                continue;
            }
            double weight = candidate.getValue() * multiplier.applyAsDouble(definition);
            weights.put(definition, weight);
            weighted += weight;
        }
        double base = weighted > 0 ? weighted / (1D - Math.min(0.99D, fixedShare)) : 1D;
        for (SeaCreatureDefinition definition : candidates.keySet()) {
            if (definition.fixedChance() > 0) {
                weights.put(definition, base * definition.fixedChance() / 100D * multiplier.applyAsDouble(definition));
            }
        }
        return weights;
    }

    static Optional<SeaCreatureDefinition> pick(Map<SeaCreatureDefinition, Double> weights, double random) {
        double remaining = random * weights.values().stream().mapToDouble(Double::doubleValue).sum();
        SeaCreatureDefinition last = null;
        for (Map.Entry<SeaCreatureDefinition, Double> entry : weights.entrySet()) {
            if (entry.getValue() <= 0) continue;
            last = entry.getKey();
            remaining -= entry.getValue();
            if (remaining < 0) break;
        }
        return Optional.ofNullable(last);
    }

    private static boolean roll(double percent) {
        return ThreadLocalRandom.current().nextDouble(100D) < percent;
    }
}
