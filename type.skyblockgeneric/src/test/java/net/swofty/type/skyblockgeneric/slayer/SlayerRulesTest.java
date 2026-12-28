package net.swofty.type.skyblockgeneric.slayer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minestom.server.entity.EntityType;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSlayer;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.loottable.BossDropRarity;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SlayerRulesTest {
    @BeforeAll
    static void loadConfiguration() {
        File file = new File("configuration/skyblock/slayers.yml");
        SlayerRegistry.loadAll(file.exists() ? file : new File("../configuration/skyblock/slayers.yml"));
    }

    @AfterAll
    static void unloadConfiguration(@TempDir Path directory) throws IOException {
        SlayerRegistry.loadAll(Files.writeString(directory.resolve("slayers.yml"), "slayers: []").toFile());
    }

    @Test
    void everyEnabledSlayerIsComplete() {
        assertEquals(SlayerType.values().length, SlayerRegistry.all().size());
        for (SlayerDefinition definition : SlayerRegistry.all()) {
            if (!definition.enabled()) continue;
            assertEquals(9, definition.levels().size(), definition.type().name());
            assertTrue(definition.tiers().size() >= 4, definition.type().name());
            assertTrue(definition.drops().size() >= 9, definition.type().name());
            definition.tiers().values().forEach(tier -> assertTrue(tier.tokenItem().isPresent()));
            assertEquals(725, definition.levels().stream().mapToInt(SlayerLevelReward::skyblockXp).sum());
        }
    }

    @Test
    void everyTierFromThreeUpHasAMiniBoss() {
        for (SlayerDefinition definition : SlayerRegistry.all()) {
            for (SlayerTier tier : definition.tiers().keySet()) {
                boolean expected = tier.number() >= 3;
                assertEquals(expected, SlayerMiniBossMob.Kind.of(definition.type(), tier, false) != null);
                assertEquals(expected, SlayerMiniBossMob.Kind.of(definition.type(), tier, true) != null);
            }
        }
        assertEquals(SlayerMiniBossMob.Kind.SVEN_ALPHA,
            SlayerMiniBossMob.Kind.of(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, true));
    }

    @Test
    void onlyTheRightMobsCount() {
        SlayerDefinition wolf = SlayerRegistry.get(SlayerType.SVEN_PACKMASTER);
        assertTrue(wolf.accepts(EntityType.WOLF, List.of(MobType.ANIMAL)));
        assertTrue(wolf.accepts(EntityType.WOLF, List.of(MobType.ANIMAL, MobType.SPOOKY)));
        assertFalse(wolf.accepts(EntityType.COW, List.of(MobType.ANIMAL)));
        assertFalse(SlayerRegistry.get(SlayerType.INFERNO_DEMONLORD)
            .accepts(EntityType.PIGLIN, List.of(MobType.HUMANOID, MobType.INFERNAL)));
        SlayerDefinition spider = SlayerRegistry.get(SlayerType.TARANTULA_BROODFATHER);
        assertFalse(spider.accepts(EntityType.SILVERFISH, List.of(MobType.ARTHROPOD)));
        SlayerDefinition zombie = SlayerRegistry.get(SlayerType.REVENANT_HORROR);
        assertTrue(zombie.accepts(EntityType.ZOMBIE_VILLAGER, List.of(MobType.UNDEAD)));
        assertFalse(zombie.accepts(EntityType.ZOMBIE, List.of(MobType.AQUATIC, MobType.UNDEAD)));
    }

    @Test
    void dropsNeedTheirSlayerLevelAndTier() {
        SlayerDefinition zombie = SlayerRegistry.get(SlayerType.REVENANT_HORROR);
        double certain = 1e9;
        assertEquals(List.of(), ids(zombie, SlayerTier.I, 9, certain, "FOUL_FLESH"));
        assertEquals(List.of("FOUL_FLESH"), ids(zombie, SlayerTier.II, 0, certain, "FOUL_FLESH"));
        assertEquals(List.of(), ids(zombie, SlayerTier.V, 6, certain, "WARDEN_HEART"));
        assertEquals(List.of("WARDEN_HEART"), ids(zombie, SlayerTier.V, 7, certain, "WARDEN_HEART"));
    }

    @Test
    void infernoDemonlordFourDropsDuplexFromLevelSix() {
        SlayerDefinition blaze = SlayerRegistry.get(SlayerType.INFERNO_DEMONLORD);
        assertEquals(List.of(), ids(blaze, SlayerTier.IV, 5, 1e9, "ENCHANTED_BOOK:DUPLEX:1"));
        assertEquals(List.of("ENCHANTED_BOOK:DUPLEX:1"), ids(blaze, SlayerTier.IV, 6, 1e9, "ENCHANTED_BOOK:DUPLEX:1"));
    }

    @Test
    void fullMeterGuaranteesTheSelectedDropOnce() {
        SlayerDefinition zombie = SlayerRegistry.get(SlayerType.REVENANT_HORROR);
        SlayerDrop scythe = drop(zombie, "SCYTHE_BLADE");
        SlayerRNGMeter.Reward selected = new SlayerRNGMeter.Reward(zombie.type(), scythe, SlayerTier.V);
        assertEquals(250_000, selected.requiredXp());
        for (int seed = 0; seed < 50; seed++) {
            List<SlayerLoot.Result> loot = SlayerLoot.roll(List.of(scythe), SlayerTier.V, 7, 0, selected, 250_000,
                new Random(seed));
            assertEquals(1, loot.getFirst().amount());
        }
        assertTrue(SlayerLoot.roll(List.of(scythe), SlayerTier.III, 7, 0, selected, 250_000, new Random(1)).isEmpty());
        assertTrue(SlayerLoot.roll(List.of(scythe), SlayerTier.V, 6, 0, selected, 250_000, new Random(1)).isEmpty());
    }

    @Test
    void meterXpFollowsTheBestTierBeaten() {
        SlayerDefinition zombie = SlayerRegistry.get(SlayerType.REVENANT_HORROR);
        assertEquals(500_000, drop(zombie, "SCYTHE_BLADE").meterXp(SlayerTier.IV));
        assertEquals(666_666, drop(zombie, "SEVERED_HAND").meterXp(SlayerTier.V));
        assertEquals(5_000, drop(zombie, "FOUL_FLESH").meterXp(SlayerTier.III));
        assertEquals(25_000_000, drop(zombie, "MATCHA_DYE").meterXp(SlayerTier.V));
        assertEquals(BossDropRarity.RARE, SlayerDrop.rarity(10));
        assertEquals(BossDropRarity.EXTRAORDINARY, SlayerDrop.rarity(2.5));
        assertEquals(BossDropRarity.PRAY_RNGESUS, SlayerDrop.rarity(0.5));
        assertEquals(BossDropRarity.RNGESUS_INCARNATE, SlayerDrop.rarity(0.02));
    }

    @Test
    void magicFindOverflowsIntoExtraCopies() {
        for (int seed = 0; seed < 50; seed++) {
            Random random = new Random(seed);
            assertEquals(2, SlayerLoot.copies(1, 100, random));
            int copies = SlayerLoot.copies(1, 150, random);
            assertTrue(copies == 2 || copies == 3);
        }
    }

    @Test
    void miniBossesNeedNineteenPercentSinceTheLastOne() {
        SlayerQuest quest = SlayerQuest.start(SlayerType.REVENANT_HORROR, SlayerTier.III);
        assertFalse(SlayerService.miniBossDue(quest.addCombatXp(474, 2_500), 2_500));
        SlayerQuest due = quest.addCombatXp(475, 2_500);
        assertTrue(SlayerService.miniBossDue(due, 2_500));
        assertFalse(SlayerService.miniBossDue(due.markMiniBossSpawned().addCombatXp(474, 2_500), 2_500));
        assertFalse(SlayerService.miniBossDue(
            SlayerQuest.start(SlayerType.REVENANT_HORROR, SlayerTier.II).addCombatXp(900, 1_000), 1_000));
    }

    @Test
    void oneKillFillsAtMostThreeQuarters() {
        SlayerTierDefinition tier = SlayerRegistry.get(SlayerType.REVENANT_HORROR).tiers().get(SlayerTier.I);
        assertEquals(75, SlayerService.questXp(5_000, tier));
        assertEquals(49, SlayerService.questXp(49, tier));
        assertEquals(0, SlayerService.questXp(0, tier));
    }

    @Test
    void tiersUnlockInOrder() {
        SlayerDefinition zombie = SlayerRegistry.get(SlayerType.REVENANT_HORROR);
        SlayerDefinition spider = SlayerRegistry.get(SlayerType.TARANTULA_BROODFATHER);
        DatapointSlayer.SlayerData data = new DatapointSlayer.SlayerData();
        assertNull(SlayerRewards.missingRequirement(data, 0, zombie, SlayerTier.I));
        assertNotNull(SlayerRewards.missingRequirement(data, 60, zombie, SlayerTier.II));
        assertNotNull(SlayerRewards.missingRequirement(data, 60, spider, SlayerTier.I));

        data.progress(zombie.type()).addCompletion(SlayerTier.I);
        assertNotNull(SlayerRewards.missingRequirement(data, 4, zombie, SlayerTier.II));
        assertNull(SlayerRewards.missingRequirement(data, 5, zombie, SlayerTier.II));

        data.progress(zombie.type()).addCompletion(SlayerTier.II);
        assertNull(SlayerRewards.missingRequirement(data, 0, spider, SlayerTier.I));

        data.progress(zombie.type()).addCompletion(SlayerTier.IV);
        assertNotNull(SlayerRewards.missingRequirement(data, 60, zombie, SlayerTier.V));
        data.progress(zombie.type()).setXp(100_000);
        assertNull(SlayerRewards.missingRequirement(data, 25, zombie, SlayerTier.V));
    }

    @Test
    void levelsGrantStatsAndCheaperQuests() {
        DatapointSlayer.SlayerData data = new DatapointSlayer.SlayerData();
        SlayerTierDefinition tier = SlayerRegistry.get(SlayerType.REVENANT_HORROR).tiers().get(SlayerTier.IV);
        assertEquals(50_000, SlayerRewards.questCost(data, tier, false));
        for (SlayerType type : List.of(SlayerType.REVENANT_HORROR, SlayerType.TARANTULA_BROODFATHER, SlayerType.SVEN_PACKMASTER)) {
            data.progress(type).setXp(100_000);
        }
        data.progress(SlayerType.REVENANT_HORROR).setXp(1_000_000);
        data.progress(SlayerType.REVENANT_HORROR).addCompletion(SlayerTier.IV);

        assertEquals(7, SlayerRewards.bonusLevel(data));
        assertEquals(48_000, SlayerRewards.questCost(data, tier, false));
        assertEquals(24_000, SlayerRewards.questCost(data, tier, true));
        // Zombie 9 gives 34 Health, Wolf 7 another 7.
        assertEquals(41, SlayerRewards.statistics(data).getOverall(ItemStatistic.HEALTH));
        assertEquals(30, SlayerRewards.statistics(data).getOverall(ItemStatistic.HEALTH_REGENERATION));
        assertEquals(2, SlayerRewards.statistics(data).getOverall(ItemStatistic.COMBAT_WISDOM));
        assertEquals(10, SlayerRegistry.get(SlayerType.SVEN_PACKMASTER).bossMagicFind(9));
        assertEquals(6, SlayerService.healSeconds(1));
        assertEquals(10, SlayerService.healSeconds(9));
    }

    @Test
    void recipesAndItemsAreBoundToSlayerLevels() {
        SlayerRegistry.RecipeUnlock unlock = SlayerRegistry.recipeUnlock(ItemType.REAPER_FALCHION);
        assertEquals(new SlayerRegistry.RecipeUnlock(SlayerType.REVENANT_HORROR, 6), unlock);
        assertNull(SlayerRegistry.recipeUnlock(ItemType.STICK));

        ItemRequirementsComponent.Requirement requirement = ItemRequirementsComponent.Requirement.parse(
            ItemRequirementsComponent.Type.PENDING, "", 0, "slayer_boss_type=wolf level=3");
        assertEquals(ItemRequirementsComponent.Type.SLAYER, requirement.type());
        assertEquals("Wolf Slayer 3", requirement.display());
        assertEquals(ItemRequirementsComponent.Type.PENDING, ItemRequirementsComponent.Requirement.parse(
            ItemRequirementsComponent.Type.PENDING, "", 0, "heart_of_the_mountain tier=5").type());
    }

    @Test
    void questAndProgressSurviveSaving() throws Exception {
        DatapointSlayer.SlayerData data = new DatapointSlayer.SlayerData();
        UUID boss = UUID.randomUUID();
        data.setAutoSlayer(true);
        data.setActiveQuest(SlayerQuest.start(SlayerType.VOIDGLOOM_SERAPH, SlayerTier.III)
            .addCombatXp(3_000, 11_000).markMiniBossSpawned().markBossSpawned(boss).markSlain());
        data.progress(SlayerType.VOIDGLOOM_SERAPH).setXp(Integer.MAX_VALUE - 1);
        data.progress(SlayerType.VOIDGLOOM_SERAPH).addXp(500);
        data.progress(SlayerType.VOIDGLOOM_SERAPH).setRewardedLevel(4);
        data.progress(SlayerType.VOIDGLOOM_SERAPH).addCompletion(SlayerTier.III);

        DatapointSlayer restored = new DatapointSlayer("slayer");
        restored.deserializeValue(new DatapointSlayer("slayer", data).getSerializedValue());
        DatapointSlayer.SlayerData loaded = restored.getValue();
        assertEquals(data.getActiveQuest(), loaded.getActiveQuest());
        assertTrue(loaded.isAutoSlayer());
        assertFalse(loaded.getActiveQuest().fightingBoss());
        assertEquals(Integer.MAX_VALUE, loaded.progress(SlayerType.VOIDGLOOM_SERAPH).getXp());
        assertEquals(4, loaded.progress(SlayerType.VOIDGLOOM_SERAPH).getRewardedLevel());
        assertEquals(new EnumMap<>(Map.of(SlayerTier.III, 1)),
            loaded.progress(SlayerType.VOIDGLOOM_SERAPH).getCompletions());
    }

    private static List<String> ids(SlayerDefinition definition, SlayerTier tier, int level, double magicFind, String id) {
        return SlayerLoot.roll(definition.drops(), tier, level, magicFind, null, 0, new Random(1)).stream()
            .map(result -> result.drop().id())
            .filter(id::equals)
            .toList();
    }

    private static SlayerDrop drop(SlayerDefinition definition, String id) {
        return definition.drops().stream().filter(drop -> drop.id().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void quickBossOfTheSlayentRingIsStoredAndOptional() {
        DatapointSlayer stored = new DatapointSlayer("slayer");
        stored.getValue().setQuickBoss("SVEN_PACKMASTER:IV");
        DatapointSlayer restored = new DatapointSlayer("slayer");
        restored.deserializeValue(stored.getSerializedValue());
        assertEquals("SVEN_PACKMASTER:IV", restored.getValue().getQuickBoss());

        restored.deserializeValue("{\"progress\":{},\"autoSlayer\":false}");
        assertNull(restored.getValue().getQuickBoss());
    }
}
