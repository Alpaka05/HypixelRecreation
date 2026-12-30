package net.swofty.type.skyblockgeneric.levels;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.text.Text;
import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryMilestones;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTM;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkyBlockExperience.PlayerSkyBlockExperience;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.levels.causes.FixedLevelCause;
import net.swofty.type.skyblockgeneric.levels.causes.LevelCause;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkyBlockLevelTest {
    private SkyBlockPlayer player;

    @BeforeAll
    static void loadLikeTheServer() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void createPlayer() {
        player = LevelTestServer.player();
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private static PlayerSkyBlockExperience experienceOf(double xp) {
        return new PlayerSkyBlockExperience(List.of(new FixedLevelCause(xp)), null);
    }

    @Test
    void everyLevelNeedsOneHundredExperience() {
        for (int level = 0; level <= SkyBlockLevelRequirement.getMaxLevel(); level++) {
            SkyBlockLevelRequirement requirement = SkyBlockLevelRequirement.getLevel(level);
            assertEquals(level * 100, requirement.getExperience());
            assertEquals(level, SkyBlockLevelRequirement.getFromTotalXP(level * 100 + 99).asInt());
            if (requirement.getNextLevel() != null) assertEquals(100, requirement.getExperienceToNextLevel());
        }
    }

    @Test
    void progressIsWhatWasGainedSinceTheLastLevel() {
        PlayerSkyBlockExperience reported = experienceOf(8_053);
        assertEquals(80, reported.getLevel().asInt());
        assertEquals(53, reported.getLevelXP());
        assertTrue(Text.parse(reported.getNextLevelDisplay()).plain().endsWith("53/100 XP"));

        assertEquals("<c>MAX", experienceOf(60_000).getNextLevelDisplay());
        assertEquals(0, experienceOf(0).getLevelXP());
        assertEquals(99, experienceOf(199).getLevelXP());
        assertEquals(0, experienceOf(200).getLevelXP());
    }

    @Test
    void thePrefixChangesEveryFortyLevels() {
        List<String> colors = List.of("<7>", "<f>", "<e>", "<a>", "<2>", "<b>", "<3>", "<9>", "<d>", "<5>", "<6>", "<c>", "<4>");
        for (int level = 0; level <= 500; level++) {
            assertEquals(colors.get(level / 40), SkyBlockLevelRequirement.getLevel(level).getColor(), "level " + level);
        }
        assertEquals(List.of(40, 80, 120, 160, 200, 240, 280, 320, 360, 400, 440, 480),
                SkyBlockLevelRequirement.getAllPrefixChanges().keySet().stream().map(SkyBlockLevelRequirement::asInt).toList());
        SkyBlockLevelRequirement.getAllPrefixChanges().keySet().forEach(level -> assertNotNull(level.getPrefixItem(), level.toString()));
        assertEquals(1, SkyBlockLevelRequirement.getLevel(40).getPreviousPrefixChanges().size());
    }

    @Test
    void reachingALevelUnlocksItsEmblemWithoutStoringIt() {
        PlayerSkyBlockExperience experience = experienceOf(1_000);
        assertTrue(experience.hasExperienceFor(new LevelCause(10)));
        assertFalse(experience.hasExperienceFor(new LevelCause(11)));
    }

    /** The totals Hypixel's own menus and the constants of NotEnoughUpdates list for each task. */
    @Test
    void tasksAreWorthWhatTheyAreOnHypixel() {
        Map<SkyBlockLevelTask, Integer> totals = Map.ofEntries(
                Map.entry(SkyBlockLevelTask.CATACOMBS_LEVEL_UP, 1_220), Map.entry(SkyBlockLevelTask.CLASS_LEVEL_UP, 1_000),
                Map.entry(SkyBlockLevelTask.COMPLETE_DUNGEONS, 540), Map.entry(SkyBlockLevelTask.BOSS_COLLECTIONS, 1_015),
                Map.entry(SkyBlockLevelTask.UNDEAD_ESSENCE_SHOP, 128), Map.entry(SkyBlockLevelTask.WITHER_ESSENCE_SHOP, 161),
                Map.entry(SkyBlockLevelTask.DRAGON_ESSENCE_SHOP, 185), Map.entry(SkyBlockLevelTask.SPIDER_ESSENCE_SHOP, 126),
                Map.entry(SkyBlockLevelTask.ICE_ESSENCE_SHOP, 121), Map.entry(SkyBlockLevelTask.CRIMSON_ESSENCE_SHOP, 194),
                Map.entry(SkyBlockLevelTask.GOLD_ESSENCE_SHOP, 188), Map.entry(SkyBlockLevelTask.DIAMOND_ESSENCE_SHOP, 226),
                Map.entry(SkyBlockLevelTask.FOREST_ESSENCE_SHOP, 171),
                Map.entry(SkyBlockLevelTask.SLAYER_LEVEL_UP, 3_825), Map.entry(SkyBlockLevelTask.SLAY_DRAGONS, 200),
                Map.entry(SkyBlockLevelTask.DEFEAT_KUUDRA, 300), Map.entry(SkyBlockLevelTask.DEFEAT_ARACHNE, 60),
                Map.entry(SkyBlockLevelTask.HEART_OF_THE_MOUNTAIN, 2_818), Map.entry(SkyBlockLevelTask.CORE_OF_THE_MOUNTAIN, 1_000),
                Map.entry(SkyBlockLevelTask.HEART_OF_THE_FOREST, 1_345), Map.entry(SkyBlockLevelTask.CENTER_OF_THE_FOREST, 250),
                Map.entry(SkyBlockLevelTask.COMMISSION_MILESTONES, 255), Map.entry(SkyBlockLevelTask.CRYSTAL_NUCLEUS, 200),
                Map.entry(SkyBlockLevelTask.FOSSIL_RESEARCH, 80), Map.entry(SkyBlockLevelTask.ROCK_MILESTONES, 100),
                Map.entry(SkyBlockLevelTask.ANITA_SHOP_UPGRADES, 250), Map.entry(SkyBlockLevelTask.TROPHY_FISH, 1_080),
                Map.entry(SkyBlockLevelTask.BANK_UPGRADES, 200), Map.entry(SkyBlockLevelTask.PERSONAL_BANK_UPGRADES, 110),
                Map.entry(SkyBlockLevelTask.THE_DOJO, 425), Map.entry(SkyBlockLevelTask.HARP_SONGS, 236),
                Map.entry(SkyBlockLevelTask.COMMUNITY_SHOP_UPGRADES, 120), Map.entry(SkyBlockLevelTask.UPGRADED_RELAYS, 45),
                Map.entry(SkyBlockLevelTask.TIMECHARMS, 800),
                Map.entry(SkyBlockLevelTask.CONSUMABLE_ITEMS, 135), Map.entry(SkyBlockLevelTask.COLLECT_MOB_TYPES, 33),
                Map.entry(SkyBlockLevelTask.MINING_FIESTA, 200), Map.entry(SkyBlockLevelTask.FISHING_FESTIVAL, 100),
                Map.entry(SkyBlockLevelTask.JACOBS_CONTEST, 130), Map.entry(SkyBlockLevelTask.SPOOKY_FESTIVAL, 225),
                Map.entry(SkyBlockLevelTask.GARDEN_LEVEL, 140), Map.entry(SkyBlockLevelTask.CROP_MILESTONES, 598),
                Map.entry(SkyBlockLevelTask.DNA_MILESTONES, 90),
                Map.entry(SkyBlockLevelTask.CROP_UPGRADES, 117), Map.entry(SkyBlockLevelTask.GARDEN_PLOTS, 120),
                Map.entry(SkyBlockLevelTask.MYTHOLOGICAL_KILLS, 100), Map.entry(SkyBlockLevelTask.RIFT_GUIDE, 357));
        totals.forEach((task, total) -> assertEquals(total.doubleValue(), task.getMaximumXp(), task.name()));
    }

    @Test
    void keysAreUniqueAndEveryGuideStageHasTasks() {
        Set<String> keys = new HashSet<>();
        for (SkyBlockLevelTask task : SkyBlockLevelTask.values()) {
            assertTrue(task.getMaximumXp() > 0 || !task.isCapped() || task == SkyBlockLevelTask.MUSEUM_PROGRESSION
                    || task == SkyBlockLevelTask.COMPLETE_OBJECTIVES, task.name());
            task.getSteps().forEach(step -> assertTrue(keys.add(step.key()), step.key()));
        }
        for (LevelsGuide stage : LevelsGuide.values()) {
            assertTrue(stage.getTopics().size() >= 4 && stage.getTopics().size() <= 21, stage.name());
        }
        assertEquals(58, LevelsGuide.STARTER.getTaskCount());
    }

    @Test
    void olderProfilesGetEverythingTheyDidExactlyOnce() {
        DatapointSkyBlockExperience datapoint = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.SKYBLOCK_EXPERIENCE, DatapointSkyBlockExperience.class);
        datapoint.deserializeValue("{\"values\":[\"skill-COMBAT-1\",\"fairy-soul-exchange-0\",\"level-3\",\"accessory-WOLF_PAW\",\"gone-1\"]}");
        assertEquals(15, player.getSkyBlockExperience().getTotalXP());

        player.getSkills().getSkills().put(SkillCategories.COMBAT, 175D);
        for (int soul = 0; soul < 10; soul++) player.getFairySouls().addExchangedFairySouls(soul);
        player.getSlayerData().progress(SlayerType.REVENANT_HORROR).addCompletion(SlayerTier.I);
        player.getCollection().set(ItemType.WHEAT, 100);

        PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        experience.refreshAll();
        double wheat = 4 * SkyBlockLevelTask.COLLECTIONS.getSteps(ItemType.WHEAT.getDisplayName()).stream()
                .filter(step -> step.completed().test(player)).count();
        assertTrue(wheat > 0);
        assertEquals(2 * 5 + 2 * 10 + 25 + wheat, experience.getTotalXP());

        experience.refreshAll();
        for (SkyBlockLevelTask task : SkyBlockLevelTask.values()) experience.refresh(task);
        experience.addExperience(SkyBlockLevelCause.getSkillCause(SkillCategories.COMBAT, 2));
        assertEquals(2 * 5 + 2 * 10 + 25 + wheat, experience.getTotalXP());

        datapoint.deserializeValue(datapoint.getSerializer().serialize(experience));
        assertEquals(2 * 5 + 2 * 10 + 25 + wheat, player.getSkyBlockExperience().getTotalXP());
    }

    @Test
    void aNewProfileStartsWithoutExperience() {
        player.getSkyBlockExperience().refreshAll();
        assertEquals(List.of(), player.getSkyBlockExperience().getCompletedExperienceCauses().stream().map(SkyBlockLevelCause::getKey).toList());
        assertEquals(0, player.getSkyBlockExperience().getTotalXP());
    }

    @Test
    void theHighestPetScoreKeepsCounting() {
        player.getPetData().addPet(new SkyBlockItem(ItemType.BEE_PET));
        PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        experience.refresh(SkyBlockLevelTask.PET_SCORE);
        double earned = experience.getTotalXP();
        assertEquals(3 * player.getPetData().getPetScore(), earned);
        assertTrue(earned > 0);

        player.getPetData().removePet(ItemType.BEE_PET);
        experience.refresh(SkyBlockLevelTask.PET_SCORE);
        assertEquals(earned, experience.getTotalXP());
    }

    @Test
    void powderCountsWhetherOrNotItWasSpent() {
        assertEquals(0, SkyBlockLevelCounter.MITHRIL_POWDER.xp(2_399));
        assertEquals(1, SkyBlockLevelCounter.MITHRIL_POWDER.xp(2_400));
        assertEquals(145, SkyBlockLevelCounter.MITHRIL_POWDER.xp(350_000));
        assertEquals(SkyBlockLevelCounter.GEMSTONE_POWDER.getMaximumXp(), SkyBlockLevelCounter.GEMSTONE_POWDER.xp(90_000_000));

        DatapointHOTM.PlayerHOTMData data = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.HOTM, DatapointHOTM.class).getValue();
        data.setMithrilPowder(4_800);
        player.getSkyBlockExperience().refreshAll();
        assertEquals(2, player.getSkyBlockExperience().getTotalXP());
    }

    @Test
    void bestiaryPaysForTiersAndEveryTenthMilestone() {
        assertEquals(99, SkyBlockLevelCounter.BESTIARY_TIERS.xp(99));
        assertEquals(110, SkyBlockLevelCounter.BESTIARY_TIERS.xp(100));
        assertEquals(3_640, SkyBlockLevelCounter.BESTIARY_TIERS.xp(3_310));
    }

    @Test
    void familyTiersFromBeforePayWhatTheBestiaryPromises() {
        BestiaryRegistry.families().stream().limit(15).forEach(family ->
                player.getBestiaryData().set(family.mobIds().getFirst(), family.maxKills()));
        int tiers = player.getBestiaryData().getTotalTiers();
        int milestones = IntStream.rangeClosed(1, player.getBestiaryData().getMilestone()).map(BestiaryMilestones::skyBlockXp).sum();
        assertTrue(milestones > 0);

        PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        experience.refresh(SkyBlockLevelTask.BESTIARY_PROGRESS);
        experience.refresh(SkyBlockLevelTask.BESTIARY_PROGRESS);
        assertEquals(tiers + milestones, experience.getTotalXP());
    }

    @Test
    void communityUpgradesCountOnceWhoeverFindsThemFirst() {
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.PROFILE_UPGRADES, DatapointMapStringLong.class)
                .setValue(new HashMap<>(Map.of("MINION_SLOTS", 3L, "GUESTS_LIMIT", 2L)));
        CommunityUpgrades.awardExperience(player);
        assertEquals(40, player.getSkyBlockExperience().getTotalXP());
        player.getSkyBlockExperience().refreshAll();
        CommunityUpgrades.awardExperience(player);
        assertEquals(40, player.getSkyBlockExperience().getTotalXP());
    }

    @Test
    void normalAndMasterModeFloorsAreSeparate() {
        player.getDungeonData().complete(CatacombsFloor.FLOOR_TWO, CatacombsMode.MASTER, DungeonClassType.MAGE, 0, 0, 0);
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.COMPLETE_DUNGEONS);
        assertEquals(50, player.getSkyBlockExperience().getTotalXP());
        player.getDungeonData().complete(CatacombsFloor.FLOOR_TWO, CatacombsMode.NORMAL, DungeonClassType.MAGE, 0, 0, 0);
        player.getSkyBlockExperience().refresh(SkyBlockLevelTask.COMPLETE_DUNGEONS);
        assertEquals(70, player.getSkyBlockExperience().getTotalXP());
    }

    @Test
    void theFirstCobblestoneMinionIsWorthNothing() {
        assertNull(SkyBlockLevelCause.getCause("minion-COBBLESTONE-1"));
        assertEquals(1, SkyBlockLevelCause.getCause("minion-COBBLESTONE-2").xpReward());
        assertEquals(12, SkyBlockLevelCause.getCause("minion-COBBLESTONE-11").xpReward());
    }

    @Test
    void aGainNamesItsTask() {
        assertEquals(SkyBlockLevelTask.SKILL_LEVEL_UP, SkyBlockLevelTask.of(SkyBlockLevelCause.getSkillCause(SkillCategories.COMBAT, 1)));
        assertNull(SkyBlockLevelTask.of(new FixedLevelCause(5)));
    }

    @Test
    void refreshingAPlayerIsCheap() {
        PlayerSkyBlockExperience experience = player.getSkyBlockExperience();
        for (int i = 0; i < 200; i++) experience.refreshAll();
        long start = System.nanoTime();
        for (int i = 0; i < 100; i++) experience.refreshAll();
        double millis = (System.nanoTime() - start) / 100 / 1e6;
        assertTrue(millis < 10, millis + " ms");
    }
}
