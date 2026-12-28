package net.swofty.type.skyblockgeneric.fishing.resolver;

import net.swofty.type.skyblockgeneric.fishing.catches.CatchPayload;
import net.swofty.type.skyblockgeneric.fishing.catches.TreasureTier;
import net.swofty.type.skyblockgeneric.fishing.registry.TreasureDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.TreasureRegistry;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreasureResolverTest {
    private static final int ROLLS = 40_000;
    private final Random random = new Random(7);

    @Test
    void treasureQualityRaisesTheUpperTiers() {
        Map<TreasureTier, Integer> plain = tiers(0);
        assertEquals(0.89, plain.get(TreasureTier.GOOD) / (double) ROLLS, 0.01);
        assertEquals(0.10, plain.get(TreasureTier.GREAT) / (double) ROLLS, 0.01);
        assertEquals(0.01, plain.get(TreasureTier.OUTSTANDING) / (double) ROLLS, 0.003);
        assertEquals(0.165, 1 - tiers(50).get(TreasureTier.GOOD) / (double) ROLLS, 0.01);
    }

    @Test
    void picksByWeightWithinTheRolledTier() {
        var treasures = List.of(treasure(TreasureTier.GOOD, "SPONGE", 1000, 1, 1),
            treasure(TreasureTier.GREAT, "CLAY_BALL", 3, 1, 1), treasure(TreasureTier.GREAT, "RAW_FISH", 1, 1, 1));

        int fish = 0;
        for (int i = 0; i < ROLLS; i++) {
            var caught = assertInstanceOf(CatchPayload.Item.class,
                TreasureResolver.pick(treasures, TreasureTier.GREAT, random).orElseThrow());
            assertEquals(TreasureTier.GREAT, caught.tier());
            if (caught.itemId().equals("RAW_FISH")) fish++;
        }
        assertEquals(0.25, fish / (double) ROLLS, 0.02);
    }

    @Test
    void fallsBackToALowerTierAndRollsCoinsInRange() {
        var coins = List.of(treasure(TreasureTier.GOOD, TreasureDefinition.COINS, 1, 100, 200));

        for (int i = 0; i < 100; i++) {
            var caught = assertInstanceOf(CatchPayload.Coins.class,
                TreasureResolver.pick(coins, TreasureTier.OUTSTANDING, random).orElseThrow());
            assertEquals(TreasureTier.GOOD, caught.tier());
            assertTrue(caught.amount() >= 100 && caught.amount() <= 200);
        }
        assertTrue(TreasureResolver.pick(List.of(), TreasureTier.GREAT, random).isEmpty());
    }

    @Test
    void everyConfiguredTableHasAllTiers() throws Exception {
        Map<String, List<TreasureDefinition>> treasures = TreasureRegistry.load(
            Path.of("..", "configuration", "skyblock", "fishing", "treasures.yml").toFile());

        assertEquals(Set.of("DEFAULT_WATER", "HUB_WATER", "BAYOU_WATERS", "GALATEA_WATER", "JERRYS_WORKSHOP_WATER",
            "DEFAULT_LAVA", "CRIMSON_ISLE_LAVA"), treasures.keySet());
        treasures.forEach((table, definitions) -> {
            assertEquals(Set.of(TreasureTier.values()),
                definitions.stream().map(TreasureDefinition::tier).collect(Collectors.toSet()), table);
            assertTrue(definitions.stream().allMatch(treasure -> treasure.weight() > 0
                && treasure.amount() > 0 && treasure.maxAmount() >= treasure.amount()), table);
        });
    }

    private Map<TreasureTier, Integer> tiers(double quality) {
        Map<TreasureTier, Integer> counts = new EnumMap<>(TreasureTier.class);
        for (int i = 0; i < ROLLS; i++) counts.merge(TreasureTier.roll(quality, random), 1, Integer::sum);
        return counts;
    }

    private static TreasureDefinition treasure(TreasureTier tier, String itemId, double weight, int amount, int maxAmount) {
        return new TreasureDefinition(tier, itemId, weight, amount, maxAmount, 25);
    }
}
