package net.swofty.type.skyblockgeneric.skilltree;

import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.datapoints.DatapointLong;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointHOTF;
import net.swofty.type.skyblockgeneric.levels.LevelTestServer;
import net.swofty.type.skyblockgeneric.levels.SkyBlockLevelCounter;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HotfTest {
    private SkyBlockPlayer player;

    @BeforeAll
    static void load() throws IOException {
        LevelTestServer.load();
    }

    @BeforeEach
    void createPlayer() {
        player = LevelTestServer.player();
    }

    private static SkillTreeState tree(Object... perksAndLevels) {
        SkillTreeState tree = new SkillTreeState();
        for (int i = 0; i < perksAndLevels.length; i += 2) tree.setLevel((String) perksAndLevels[i], (int) perksAndLevels[i + 1]);
        return tree;
    }

    private static TreeNodeDefinition node(String id) {
        return HotfService.definition().node(id);
    }

    private static long totalCost(String id) {
        return LongStream.range(1, node(id).maxLevel()).map(level -> node(id).cost((int) level)).sum();
    }

    private void set(SkyBlockDataHandler.Data key, long value) {
        player.getSkyblockDataHandler().get(key, DatapointLong.class).setValue(value);
    }

    @Test
    void thePerksOfTheFirstThreeTiersCostWhatPlayersCounted() {
        assertEquals(1_758_267, totalCost("sweep"));
        assertEquals(945_621, totalCost("forest_fisher"));
        assertEquals(14_617_237, HotfService.definition().nodes().stream().filter(node -> node.y() >= 5)
                .mapToLong(node -> totalCost(node.id())).sum());
        assertEquals(52_172_500, HotfService.definition().nodes().stream()
                .filter(node -> node.y() < 5 && !HotfService.isFree(node)).mapToLong(node -> totalCost(node.id())).sum());
        assertEquals(650_000, totalCost(HotfService.CENTER));
    }

    @Test
    void everyPerkCanBeReachedAndRendered() {
        Set<String> reached = new HashSet<>(Set.of("sweep"));
        boolean grew = true;
        while (grew) {
            grew = false;
            for (TreeNodeDefinition node : HotfService.definition().nodes()) {
                if (HotfService.neighbours(node).stream().anyMatch(other -> reached.contains(other.id()))) grew |= reached.add(node.id());
            }
        }
        assertEquals(HotfService.definition().nodes().size(), reached.size());
        for (TreeNodeDefinition node : HotfService.definition().nodes()) {
            for (int level : List.of(1, node.maxLevel())) {
                for (String line : node.renderLore(level, 8, 5)) assertFalse(Text.of(line).plain().contains("{"), line);
            }
        }
    }

    @Test
    void tiersFollowFromTheExperienceOfOldProfiles() {
        assertEquals(1, HotfService.tier(player));
        assertEquals(1, HotfService.availableTokens(player));
        set(SkyBlockDataHandler.Data.HOTF_EXPERIENCE, 11_999);
        assertEquals(2, HotfService.tier(player));
        assertEquals(3, HotfService.availableTokens(player));
        assertEquals(8, HotfService.tier(547_000));
    }

    @Test
    void perksNeedTheirTierANeighbourAndWhispers() {
        set(SkyBlockDataHandler.Data.HOTF_EXPERIENCE, 12_000);
        assertEquals(0, HotfService.upgrade(player, node("foraging_fortune"), 1));
        assertEquals(List.of("Tier 5"), HotfService.missingRequirements(player, node(HotfService.CENTER)));
        assertEquals(1, HotfService.upgrade(player, node("sweep"), 10));
        assertEquals(1, HotfService.upgrade(player, node("foraging_fortune"), 1));
        assertEquals(List.of("Luck of the Forest"), HotfService.missingRequirements(player, node("damage_boost")).stream()
                .filter("Luck of the Forest"::equals).toList());

        set(SkyBlockDataHandler.Data.FOREST_WHISPERS, 27 + 64 + 10);
        assertEquals(2, HotfService.upgrade(player, node("sweep"), 10));
        assertEquals(10, HotfService.whispers(player));
        assertEquals(101, HotfService.totalWhispers(player));
        assertEquals(3, HotfService.availableTokens(player));
    }

    @Test
    void resettingGivesEverythingBackExceptTheCenter() {
        set(SkyBlockDataHandler.Data.HOTF_EXPERIENCE, 97_000);
        set(SkyBlockDataHandler.Data.FOREST_WHISPERS, 100_000);
        int tokens = HotfService.availableTokens(player);
        HotfService.upgrade(player, node("sweep"), 5);
        HotfService.upgrade(player, node(HotfService.CENTER), 2);
        assertEquals(tokens, HotfService.availableTokens(player));

        assertTrue(HotfService.resetActiveTree(player));
        assertFalse(HotfService.resetActiveTree(player));
        assertEquals(50_000, HotfService.whispers(player));
        assertEquals(tokens + 1, HotfService.availableTokens(player));
        assertEquals(2, HotfService.activeTree(player).level(HotfService.CENTER));
    }

    @Test
    void boughtSlotsHoldATreeOfTheirOwn() {
        HotfService.upgrade(player, node("sweep"), 1);
        assertFalse(LoadoutManager.switchTree(player, SkillTreeType.HOTF, 2));
        long now = System.currentTimeMillis();
        player.setGems(150);
        CommunityUpgrades.start(player, CommunityUpgrade.HOTF_SLOTS, now - Duration.ofDays(6).toMillis());
        CommunityUpgrades.claim(player, CommunityUpgrade.HOTF_SLOTS, now);
        assertTrue(LoadoutManager.switchTree(player, SkillTreeType.HOTF, 2));
        assertEquals(0, HotfService.activeTree(player).level("sweep"));
        assertEquals(1, HotfService.availableTokens(player));
        assertEquals(1, HotfService.upgrade(player, node("sweep"), 1));
    }

    @Test
    void treesSurviveSaving() {
        DatapointHOTF.PlayerHOTFData data = new DatapointHOTF.PlayerHOTFData();
        SkillTreeState tree = data.getTreeStates()[3];
        tree.setLevel("sweep", 7);
        tree.setEnabled("sweep", false);
        tree.setSelectedAbility("axe_toss");
        data.addGift(20_000);
        DatapointHOTF datapoint = new DatapointHOTF("hotf", data);
        DatapointHOTF.PlayerHOTFData loaded = datapoint.getSerializer().deserialize(datapoint.getSerializer().serialize(data));

        assertEquals(7, loaded.getTreeStates()[3].level("sweep"));
        assertFalse(loaded.getTreeStates()[3].isEnabled("sweep"));
        assertEquals("axe_toss", loaded.getTreeStates()[3].getSelectedAbility());
        assertNull(loaded.getTreeStates()[0].getSelectedAbility());
        assertEquals(1, loaded.giftsOn(20_000));
        assertEquals(0, loaded.giftsOn(20_001));
    }

    @Test
    void perksGrantTheirStatistics() {
        SkillTreeState tree = tree("sweep", 50, "foraging_madness", 1, "foraging_fortune", 10, "strength_boost", 50,
                "efficient_forager", 100, HotfService.CENTER, 3, "galateas_might", 50);
        ItemStatistics hub = HotfPerks.statistics(tree, false);
        assertEquals(63, hub.getOverall(ItemStatistic.SWEEP), 1e-9);
        assertEquals(80, hub.getOverall(ItemStatistic.FORAGING_FORTUNE));
        assertEquals(15, hub.getOverall(ItemStatistic.FORAGING_WISDOM), 1e-9);
        assertEquals(0, hub.getOverall(ItemStatistic.STRENGTH));
        assertEquals(125, HotfPerks.statistics(tree, true).getOverall(ItemStatistic.STRENGTH), 1e-9);
        tree.setEnabled("sweep", false);
        assertEquals(10.5, HotfPerks.statistics(tree, false).getOverall(ItemStatistic.SWEEP), 1e-9);
    }

    @Test
    void strengthIsConvertedUpToItsCap() {
        ItemStatistics total = ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 3_000D).build();
        ItemStatistics converted = HotfPerks.convertStatistics(tree("forest_strength", 50), total);
        assertEquals(50, converted.getOverall(ItemStatistic.SWEEP), 1e-9);
        assertEquals(50, converted.getOverall(ItemStatistic.FORAGING_FORTUNE), 1e-9);
    }

    @Test
    void theDailyGiftBonusEnds() {
        SkillTreeState tree = tree("250_gifts", 40, "luck_of_the_forest", 40, "tree_whisperer", 1, HotfService.CENTER, 3);
        assertEquals(1.6, HotfPerks.lootMultiplier(tree, 249), 1e-9);
        assertEquals(1.2, HotfPerks.lootMultiplier(tree, 250), 1e-9);
        assertEquals(240, HotfPerks.whispersPerGift(tree, 249));
        assertEquals(220, HotfPerks.whispersPerGift(tree, 250));
    }

    @Test
    void theCenterStrengthensTheAxeAbilities() {
        assertEquals(1, HotfPerks.abilityLevel(1));
        assertEquals(2, HotfPerks.abilityLevel(2));
        assertEquals(210, HotfAbilityService.cooldownSeconds(HotfAbilityService.DAMAGE_BOOST, 1));
        assertEquals(119, HotfAbilityService.cooldownSeconds(HotfAbilityService.AXE_TOSS, 2));
        assertEquals(20, HotfAbilityService.durationSeconds(HotfAbilityService.MANIAC_SLICER, 1));
        assertEquals(12, HotfAbilityService.sweepForMana(1_299));
    }

    @Test
    void theForestIsWorthSkyBlockExperienceOnce() {
        assertEquals(250, SkyBlockLevelCounter.FOREST_WHISPERS.xp(600_000));
        assertEquals(620, SkyBlockLevelCounter.FOREST_WHISPERS.getMaximumXp());

        set(SkyBlockDataHandler.Data.HOTF_EXPERIENCE, 97_000);
        player.getSkyBlockExperience().refreshAll();
        assertEquals(35 + 45 + 60 + 75 + 90, player.getSkyBlockExperience().getTotalXP());
        HotfService.upgrade(player, node(HotfService.CENTER), 1);
        player.getSkyBlockExperience().refreshAll();
        assertEquals(35 + 45 + 60 + 75 + 90 + 25, player.getSkyBlockExperience().getTotalXP());
    }
}
