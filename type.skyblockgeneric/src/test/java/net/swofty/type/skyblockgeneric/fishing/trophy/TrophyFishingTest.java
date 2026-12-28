package net.swofty.type.skyblockgeneric.fishing.trophy;

import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointTrophyFish;
import net.swofty.type.skyblockgeneric.fishing.catches.TrophyTier;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.TrophyFishDefinition;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrophyFishingTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private static final TrophyConditions NOWHERE = conditions("CRIMSON_ISLE", 0, 0, null, 100, 0, 99, 99, false);

    @TempDir
    static Path empty;

    @BeforeAll
    static void loadConfiguration() {
        FishingRegistry.loadAll(CONFIGURATION.resolve("fishing").toFile());
    }

    @AfterAll
    static void clearConfiguration() {
        FishingRegistry.loadAll(empty.toFile());
    }

    @Test
    void onlyUnconditionalFishAreCaughtWithoutPreparation() {
        assertEquals(Set.of("BLOBFISH", "LAVAHORSE"), catchable(NOWHERE));
    }

    @Test
    void everyConditionUnlocksItsFish() {
        assertUnlocks("SULPHUR_SKITTER", conditions("CRIMSON_ISLE", 0, 0, null, 100, 0, 4, 99, false));
        assertUnlocks("OBFUSCATED_1", conditions("CRIMSON_ISLE", 0, 0, "CORRUPTED_BAIT", 100, 0, 99, 99, false));
        assertUnlocks("OBFUSCATED_2", conditions("CRIMSON_ISLE", 0, 0, "BRONZE_OBFUSCATED_1", 100, 0, 99, 99, false));
        assertUnlocks("OBFUSCATED_3", conditions("CRIMSON_ISLE", 0, 0, "BRONZE_OBFUSCATED_2", 100, 0, 99, 99, false));
        assertUnlocks("SLUGFISH", conditions("CRIMSON_ISLE", 20_000, 0, null, 100, 0, 99, 99, false));
        assertUnlocks("SLUGFISH", conditions("CRIMSON_ISLE", 10_000, 0.5, null, 100, 0, 99, 99, false));
        assertUnlocks("MANA_RAY", conditions("CRIMSON_ISLE", 0, 0, null, 1_200, 0, 99, 99, false));
        assertUnlocks("STEAMING_HOT_FLOUNDER", conditions("BLAZING_VOLCANO", 0, 0, null, 100, 0, 99, 2, false));
        assertUnlocks("GUSHER", conditions("BLAZING_VOLCANO", 0, 0, null, 100, 0, 99, 99, true));
        assertUnlocks("FLYFISH", conditions("BLAZING_VOLCANO", 0, 0, null, 100, 8, 99, 99, false));
        assertUnlocks("SKELETON_FISH", conditions("DRAGONTAIL", 0, 0, null, 100, 0, 99, 99, false));
        assertUnlocks("MOLDFIN", conditions("SCARLETON_PLAZA", 0, 0, null, 100, 0, 99, 99, false));
        assertUnlocks("SOUL_FISH", conditions("STRONGHOLD", 0, 0, null, 100, 0, 99, 99, false));
        assertUnlocks("KARATE_FISH", conditions("DOJO", 0, 0, null, 100, 0, 99, 99, false));
        assertFalse(catchable(conditions("DOJO", 0, 0, null, 100, 8, 99, 2, true)).contains("FLYFISH"));
    }

    @Test
    void vanilleNeedsAnUnenchantedStarterLavaRod() {
        assertTrue(rod("STARTER_LAVA_ROD", false).allow(FishingRegistry.getTrophyFish("VANILLE")));
        assertFalse(rod("STARTER_LAVA_ROD", true).allow(FishingRegistry.getTrophyFish("VANILLE")));
        assertFalse(rod("MAGMA_ROD", false).allow(FishingRegistry.getTrophyFish("VANILLE")));
    }

    @ParameterizedTest
    @CsvSource({"DIAMOND,0,0.002", "GOLD,0,0.02", "SILVER,0,0.25", "DIAMOND,6,0.00224", "GOLD,6,0.0224", "SILVER,6,0.28", "BRONZE,6,1"})
    void charmScalesEveryTierExceptBronze(TrophyTier tier, int charm, double expected) {
        assertEquals(expected, TrophyFishRolls.tierChance(tier, charm), 1e-9);
    }

    @Test
    void pityGuaranteesGoldThenDiamond() {
        TrophyFishDefinition blobfish = FishingRegistry.getTrophyFish("BLOBFISH");
        DatapointTrophyFish.TrophyFishData data = new DatapointTrophyFish.TrophyFishData();
        repeat(data, "BLOBFISH", TrophyTier.BRONZE, 99);
        assertTrue(TrophyFishRolls.pity(List.of(blobfish), data).isEmpty());

        repeat(data, "BLOBFISH", TrophyTier.BRONZE, 1);
        assertEquals(TrophyTier.GOLD, TrophyFishRolls.pity(List.of(blobfish), data).orElseThrow().tier());

        repeat(data, "BLOBFISH", TrophyTier.GOLD, 1);
        assertTrue(TrophyFishRolls.pity(List.of(blobfish), data).isEmpty());

        repeat(data, "BLOBFISH", TrophyTier.BRONZE, 499);
        assertEquals(TrophyTier.DIAMOND, TrophyFishRolls.pity(List.of(blobfish), data).orElseThrow().tier());
    }

    @Test
    void trophyChanceIsCappedAndMultipliesTheBaseChance() {
        DatapointTrophyFish.TrophyFishData data = new DatapointTrophyFish.TrophyFishData();
        List<TrophyFishDefinition> blobfish = List.of(FishingRegistry.getTrophyFish("BLOBFISH"));
        int rolls = 20_000;
        int caught = 0;
        for (int i = 0; i < rolls; i++) {
            if (TrophyFishRolls.roll(blobfish, NOWHERE, data, 10_000, () -> TrophyTier.BRONZE).isPresent()) caught++;
        }
        assertEquals(0.625, caught / (double) rolls, 0.02);
    }

    @Test
    void ranksCountDistinctFishAtTheirTierOrAbove() {
        DatapointTrophyFish.TrophyFishData data = new DatapointTrophyFish.TrophyFishData();
        List<TrophyFishDefinition> fish = FishingRegistry.getTrophyFish();
        repeat(data, "BLOBFISH", TrophyTier.BRONZE, 50);
        assertEquals(1, TrophyFisherRank.NOVICE.caught(data));

        fish.stream().limit(15).forEach(entry -> repeat(data, entry.id(), TrophyTier.GOLD, 1));
        assertTrue(TrophyFisherRank.NOVICE.isReached(data));
        assertFalse(TrophyFisherRank.ADEPT.isReached(data));

        fish.forEach(entry -> repeat(data, entry.id(), TrophyTier.DIAMOND, 1));
        assertTrue(TrophyFisherRank.ADEPT.isReached(data));
        assertTrue(TrophyFisherRank.EXPERT.isReached(data));
        assertFalse(TrophyFisherRank.MASTER.isReached(data));

        for (TrophyTier tier : TrophyTier.values()) fish.forEach(entry -> repeat(data, entry.id(), tier, 1));
        assertTrue(TrophyFisherRank.MASTER.isReached(data));
    }

    @Test
    void claimedRanksSurviveSavingAndProfilesWithoutThem() {
        DatapointTrophyFish.TrophyFishData data = new DatapointTrophyFish.TrophyFishData();
        repeat(data, "GUSHER", TrophyTier.SILVER, 2);
        data.getClaimedRanks().add(TrophyFisherRank.NOVICE);
        DatapointTrophyFish saved = new DatapointTrophyFish("trophy_fish", data);

        DatapointTrophyFish loaded = new DatapointTrophyFish("trophy_fish");
        loaded.deserializeValue(saved.getSerializedValue());
        assertTrue(loaded.getValue().hasClaimed(TrophyFisherRank.NOVICE));
        assertEquals(2, loaded.getValue().getProgress("GUSHER").count(TrophyTier.SILVER));

        loaded.deserializeValue("{\"fish\":{}}");
        assertTrue(loaded.getValue().getClaimedRanks().isEmpty());
    }

    @Test
    void filletValuesMatchOdgersPrices() {
        assertEquals(4, TrophyFishFilleting.value(ItemType.BRONZE_BLOBFISH));
        assertEquals(1300, TrophyFishFilleting.value(ItemType.DIAMOND_GOLDEN_FISH));
        assertEquals(700, TrophyFishFilleting.value(ItemType.SILVER_OBFUSCATED_3));
        assertEquals(0, TrophyFishFilleting.value(ItemType.MAGMAFISH));
        assertEquals(0, TrophyFishFilleting.value(null));
    }

    @Test
    void fishAndTierNamesRenderInTheirColour() {
        TrophyFishDefinition lavahorse = FishingRegistry.getTrophyFish("LAVAHORSE");
        assertEquals("Lavahorse", lavahorse.coloredName().plain());
        assertEquals(Text.of("<9>Lavahorse").asComponent().compact(), lavahorse.coloredName().asComponent().compact());
        assertEquals("Obfuscated 1", FishingRegistry.getTrophyFish("OBFUSCATED_1").coloredName().plain());
        assertEquals(Text.of("<8><l>BRONZE").asComponent().compact(),
                Text.of("<color:{}><l>{}</l>", TrophyTier.BRONZE.colour(), "BRONZE").asComponent().compact());
    }

    @Test
    void everyLavaTableEntryIsARealItem() {
        for (String table : List.of("DEFAULT_LAVA", "CRIMSON_ISLE_LAVA")) {
            FishingTableDefinition definition = FishingRegistry.getTable(table);
            for (FishingTableDefinition.LootEntry entry : definition.items()) {
                assertNotNull(ItemType.valueOf(entry.itemId()));
                int amount = entry.rollAmount();
                assertTrue(amount >= entry.amount() && amount <= entry.maxAmount(), entry.itemId());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"fishing/lava_fishing.yml", "fishing/trophy_fish.yml", "fishing/rods.yml",
            "sacks/trophyFishingSacks.yml", "accessories/odger.yml"})
    @SuppressWarnings("unchecked")
    void itemConfigurationParses(String file) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(CONFIGURATION.resolve("items").resolve(file).toFile());
        for (Map<String, Object> item : (List<Map<String, Object>>) root.get("items")) {
            assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
        }
    }

    private static void repeat(DatapointTrophyFish.TrophyFishData data, String fish, TrophyTier tier, int times) {
        for (int i = 0; i < times; i++) data.getProgress(fish).increment(tier.name());
    }

    private static void assertUnlocks(String fish, TrophyConditions conditions) {
        assertFalse(catchable(NOWHERE).contains(fish), fish);
        assertTrue(catchable(conditions).contains(fish), fish);
    }

    private static Set<String> catchable(TrophyConditions conditions) {
        return FishingRegistry.getTrophyFish().stream().filter(conditions::allow)
                .map(TrophyFishDefinition::id).collect(Collectors.toSet());
    }

    private static TrophyConditions rod(String rod, boolean enchanted) {
        return new TrophyConditions("CRIMSON_ISLE", 10, 0, 0, rod, enchanted, null, 100, 0, 5, 99, 99, false);
    }

    private static TrophyConditions conditions(String region, long castMs, double slugReduction, String bait, double mana,
                                               double depth, double sulphur, double geyser, boolean eruption) {
        return new TrophyConditions(region, 10, castMs, slugReduction, "MAGMA_ROD", false, bait, mana, depth, 5,
                sulphur, geyser, eruption);
    }
}
