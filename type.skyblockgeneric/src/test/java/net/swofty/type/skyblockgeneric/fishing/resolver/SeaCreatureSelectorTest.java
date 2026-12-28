package net.swofty.type.skyblockgeneric.fishing.resolver;

import net.swofty.commons.ServerType;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.fishing.tag.FishingTagRegistry;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeaCreatureSelectorTest {
    private static final SeaCreatureDefinition COMMON = creature("SQUID", "COMMON", 0);
    private static final SeaCreatureDefinition EPIC = creature("OUTPOST_PROTECTOR", "EPIC", 0);
    private static final SeaCreatureDefinition LEGENDARY = creature("YETI", "LEGENDARY", 0);
    private static final SeaCreatureDefinition CARROT_KING = creature("CARROT_KING", "RARE", 5);

    @Test
    void picksCreaturesInProportionToTheirWeight() {
        Map<SeaCreatureDefinition, Double> weights = weights(COMMON, 75D, EPIC, 25D);

        assertEquals(COMMON, SeaCreatureSelector.pick(weights, 0D).orElseThrow());
        assertEquals(COMMON, SeaCreatureSelector.pick(weights, 0.74D).orElseThrow());
        assertEquals(EPIC, SeaCreatureSelector.pick(weights, 0.76D).orElseThrow());
        assertEquals(EPIC, SeaCreatureSelector.pick(weights, 0.999D).orElseThrow());
        assertTrue(SeaCreatureSelector.pick(Map.of(), 0.5D).isEmpty());
    }

    @Test
    void fixedChanceCreaturesTakeExactlyTheirShare() {
        Map<SeaCreatureDefinition, Double> weights = SeaCreatureSelector.effectiveWeights(
                weights(COMMON, 1200D, CARROT_KING, 0D), definition -> 1D);

        double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        assertEquals(0.05D, weights.get(CARROT_KING) / total, 1e-9);
    }

    @Test
    void hookAndBaitOfTheSameRarityMultiply() {
        List<Map<String, Double>> bonuses = List.of(Map.of("EPIC", 25D), Map.of("EPIC", 25D));

        assertEquals(1.5625D, SeaCreatureSelector.weightMultiplier(EPIC, bonuses, 100D, false), 1e-9);
        assertEquals(1D, SeaCreatureSelector.weightMultiplier(COMMON, bonuses, 100D, false), 1e-9);
    }

    @Test
    void baitTrackingAddsUpWithThePlayersOwn() {
        assertEquals(1.35D, SeaCreatureSelector.weightMultiplier(LEGENDARY, List.of(Map.of("LEGENDARY", 25D)), 10D, false), 1e-9);
    }

    @Test
    void squidHatDoublesSquids() {
        assertEquals(2D, SeaCreatureSelector.weightMultiplier(COMMON, List.of(), 0D, true), 1e-9);
        assertEquals(1D, SeaCreatureSelector.weightMultiplier(EPIC, List.of(), 0D, true), 1e-9);
    }

    @Test
    void luckyCategoriesAreCapped() {
        assertEquals(15D, SeaCreatureSelector.LuckyCategory.SPOOKY.chance(0D));
        assertEquals(50D, SeaCreatureSelector.LuckyCategory.SPOOKY.chance(35D));
        assertEquals(75D, SeaCreatureSelector.LuckyCategory.SPOOKY.chance(500D));
        assertEquals(80D, SeaCreatureSelector.LuckyCategory.SHARK.chance(500D));
        assertEquals(85D, SeaCreatureSelector.LuckyCategory.HOTSPOT.chance(500D));
    }

    @Test
    void festivalFisherNeedsTwoPieces() {
        assertEquals(0D, SeaCreatureSelector.festivalFisherBonus(1));
        assertEquals(10D, SeaCreatureSelector.festivalFisherBonus(2));
        assertEquals(20D, SeaCreatureSelector.festivalFisherBonus(4));
    }

    @Test
    void regionTableBeatsIslandTableBeatsGeneralTable() {
        FishingTableDefinition general = table("GENERAL", List.of(), List.of());
        FishingTableDefinition island = table("ISLAND", List.of(), List.of(ServerType.SKYBLOCK_GALATEA));
        FishingTableDefinition region = table("REGION", List.of("TOMB_FLOODWAY"), List.of());
        List<FishingTableDefinition> tables = List.of(general, island, region);

        assertEquals(region, find(tables, "TOMB_FLOODWAY", ServerType.SKYBLOCK_GALATEA));
        assertEquals(island, find(tables, null, ServerType.SKYBLOCK_GALATEA));
        assertEquals(general, find(tables, "BIRCH_PARK", ServerType.SKYBLOCK_THE_PARK));
    }

    private static FishingTableDefinition find(List<FishingTableDefinition> tables, String region, ServerType server) {
        return FishingLootResolver.findTable(tables, FishingMedium.WATER, region, server).orElseThrow();
    }

    private static FishingTableDefinition table(String id, List<String> regions, List<ServerType> servers) {
        return new FishingTableDefinition(id, regions, servers, List.of(FishingMedium.WATER),
                List.of(), List.of(), List.of(), List.of());
    }

    private static SeaCreatureDefinition creature(String id, String rarity, double fixedChance) {
        return new SeaCreatureDefinition(id, 1, 0D, null, FishingTagRegistry.resolve(List.of("WATER", rarity)), 0D, fixedChance, null);
    }

    private static Map<SeaCreatureDefinition, Double> weights(SeaCreatureDefinition first, double firstWeight,
                                                              SeaCreatureDefinition second, double secondWeight) {
        Map<SeaCreatureDefinition, Double> weights = new LinkedHashMap<>();
        weights.put(first, firstWeight);
        weights.put(second, secondWeight);
        return weights;
    }
}
