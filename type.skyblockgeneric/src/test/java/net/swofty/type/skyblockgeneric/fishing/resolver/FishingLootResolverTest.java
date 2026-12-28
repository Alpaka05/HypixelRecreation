package net.swofty.type.skyblockgeneric.fishing.resolver;

import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.fishing.FishingMedium;
import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.fishing.resolver.FishingLootResolver.SeaCreatureCandidate;
import net.swofty.type.skyblockgeneric.fishing.tag.FishingTagRegistry;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingLootResolverTest {
    private static final int ROLLS = 40_000;
    private final Random random = new Random(7);

    @Test
    void seaCreaturesAreChosenByWeight() {
        var candidates = List.of(creature("A", 3, "COMMON"), creature("B", 1, "RARE"));

        assertEquals(0.25, share("B", candidates, List.of()), 0.02);
    }

    @Test
    void matchingHookAndBaitMultiplyTheWeight() {
        var candidates = List.of(creature("A", 1, "COMMON"), creature("B", 1, "RARE"));

        double weight = 1.25 * 1.25;
        assertEquals(weight / (weight + 1),
            share("A", candidates, List.of(Map.of("COMMON", 25D), Map.of("COMMON", 25D))), 0.02);
    }

    @Test
    void luckyCategoriesReplaceTheRegularCreatures() {
        var candidates = List.of(creature("A", 1_000_000, "COMMON"), creature("HOT", 1, "HOTSPOT"));

        assertEquals(0.15, share("HOT", candidates, List.of()), 0.02);
        assertEquals(0.55, share("HOT", candidates, List.of(Map.of("HOTSPOT", 20D), Map.of("HOTSPOT", 20D))), 0.02);
    }

    @Test
    void noCandidatesMeansNoSeaCreature() {
        assertTrue(FishingLootResolver.pickSeaCreature(List.of(), List.of(), random).isEmpty());
    }

    @Test
    void treasureQualityRaisesTheUpperTiers() {
        Map<TreasureTier, Integer> plain = tiers(0);
        assertEquals(0.89, plain.get(TreasureTier.GOOD) / (double) ROLLS, 0.01);
        assertEquals(0.10, plain.get(TreasureTier.GREAT) / (double) ROLLS, 0.01);
        assertEquals(0.01, plain.get(TreasureTier.OUTSTANDING) / (double) ROLLS, 0.003);
        assertEquals(0.165, 1 - tiers(50).get(TreasureTier.GOOD) / (double) ROLLS, 0.01);
    }

    @Test
    void treasureFallsBackToALowerTierAndRollsCoins() {
        var coins = new FishingTableDefinition.LootEntry("COINS", 1, 100, 200, 10, TreasureTier.GOOD);

        for (int i = 0; i < 100; i++) {
            CatchPayload payload = FishingLootResolver.pickTreasure(List.of(coins), TreasureTier.OUTSTANDING, random).orElseThrow();
            CatchPayload.Coins caught = assertInstanceOf(CatchPayload.Coins.class, payload);
            assertEquals(TreasureTier.GOOD, caught.tier());
            assertTrue(caught.amount() >= 100 && caught.amount() <= 200);
        }
        assertTrue(FishingLootResolver.pickTreasure(List.of(), TreasureTier.GREAT, random).isEmpty());
    }

    @Test
    void theMostSpecificTableWins() {
        var fallback = table("FALLBACK", FishingMedium.WATER);
        var island = table("ISLAND", FishingMedium.WATER, "HUB");
        var region = table("REGION", FishingMedium.WATER, "FISHING_OUTPOST");
        var lava = table("LAVA", FishingMedium.LAVA, "HUB");
        var tables = List.of(fallback, lava, island, region);

        assertEquals(region, FishingLootResolver.selectTable(tables, FishingMedium.WATER, "FISHING_OUTPOST", "HUB").orElseThrow());
        assertEquals(island, FishingLootResolver.selectTable(tables, FishingMedium.WATER, "VILLAGE", "HUB").orElseThrow());
        assertEquals(island, FishingLootResolver.selectTable(tables, FishingMedium.WATER, null, "HUB").orElseThrow());
        assertEquals(fallback, FishingLootResolver.selectTable(tables, FishingMedium.WATER, null, null).orElseThrow());
        assertTrue(FishingLootResolver.selectTable(tables, FishingMedium.LAVA, null, "THE_END").isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void configuredLootOnlyUsesExistingItemsAndTiers() throws Exception {
        Map<String, Object> root = YamlFileUtils.loadYaml(
            Path.of("..", "configuration", "skyblock", "fishing", "tables.yml").toFile());
        for (Map<String, Object> table : (List<Map<String, Object>>) root.get("tables")) {
            for (String pool : List.of("items", "treasures", "junk")) {
                for (Map<String, Object> entry : (List<Map<String, Object>>) table.get(pool)) {
                    String itemId = (String) entry.get("itemId");
                    if (!FishingTableDefinition.LootEntry.COINS.equals(itemId)) {
                        assertNotNull(ItemType.get(itemId), itemId);
                    }
                    if (entry.containsKey("tier")) TreasureTier.valueOf((String) entry.get("tier"));
                }
            }
        }
    }

    private double share(String id, List<SeaCreatureCandidate> candidates, List<Map<String, Double>> bonuses) {
        int hits = 0;
        for (int i = 0; i < ROLLS; i++) {
            if (FishingLootResolver.pickSeaCreature(candidates, bonuses, random).orElseThrow().id().equals(id)) hits++;
        }
        return hits / (double) ROLLS;
    }

    private Map<TreasureTier, Integer> tiers(double quality) {
        Map<TreasureTier, Integer> counts = new EnumMap<>(TreasureTier.class);
        for (int i = 0; i < ROLLS; i++) counts.merge(TreasureTier.roll(quality, random), 1, Integer::sum);
        return counts;
    }

    private static SeaCreatureCandidate creature(String id, double weight, String... tags) {
        return new SeaCreatureCandidate(new SeaCreatureDefinition(id, 0, 0, FishingTagRegistry.resolve(List.of(tags))), weight);
    }

    private static FishingTableDefinition table(String id, FishingMedium medium, String... regions) {
        return new FishingTableDefinition(id, List.of(regions), List.of(medium), List.of(), List.of(), List.of(), List.of());
    }
}
