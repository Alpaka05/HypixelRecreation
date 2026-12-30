package net.swofty.dungeons.catacombs;

import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.CatacombsLoot;
import net.swofty.dungeons.catacombs.run.CatacombsRunConfig;
import net.swofty.dungeons.catacombs.run.CatacombsRunState;
import net.swofty.dungeons.catacombs.run.DungeonRoomState;
import net.swofty.dungeons.catacombs.run.DungeonScoreRank;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatacombsRulesTest {
    private static CatacombsRunState run(CatacombsFloor floor, int rooms, int secrets) {
        return CatacombsRunState.start(new CatacombsRunConfig(CatacombsAPI.floor(floor, CatacombsMode.NORMAL),
                Map.of(UUID.randomUUID(), DungeonClassType.MAGE, UUID.randomUUID(), DungeonClassType.TANK), rooms, secrets));
    }

    @Test
    void levelsFollowTheDungeoneeringTable() {
        assertEquals(0, CatacombsLevels.level(49));
        assertEquals(1, CatacombsLevels.level(50));
        assertEquals(2, CatacombsLevels.level(125));
        assertEquals(24, CatacombsLevels.level(488_640));
        assertEquals(50, CatacombsLevels.level(569_809_640));
        assertEquals(10, CatacombsLevels.progress(135));
    }

    @Test
    void fullClearWithRequiredSecretsScoresThreeHundred() {
        CatacombsRunState run = run(CatacombsFloor.FLOOR_ONE, 10, 20);
        for (int room = 0; room < 10; room++) run.markRoom(room, DungeonRoomState.COMPLETED);
        for (int secret = 0; secret < 6; secret++) run.recordSecret();
        assertEquals(300, run.score().total());
        assertEquals(DungeonScoreRank.S_PLUS, run.score().rank());
    }

    @Test
    void deathsPuzzlesAndMissingRoomsLowerTheScore() {
        CatacombsRunState run = run(CatacombsFloor.FLOOR_ONE, 10, 20);
        for (int room = 0; room < 5; room++) run.markRoom(room, DungeonRoomState.COMPLETED);
        run.recordDeath(false).failPuzzle(7);
        assertEquals(20 + 40 - 2 - 10, run.score().skill());
        assertEquals(30, run.score().exploration());
        assertEquals(100, run.score().speed());
    }

    @Test
    void entranceScoreIsReducedToSeventyPercent() {
        CatacombsRunState run = run(CatacombsFloor.ENTRANCE, 1, 0);
        run.markRoom(0, DungeonRoomState.COMPLETED);
        assertEquals(210, run.score().total());
    }

    @Test
    void chestsUnlockByScoreAndMilestone() {
        assertEquals(List.of(), CatacombsRewardChest.availableChests(CatacombsFloor.FLOOR_ONE, 300, 1));
        assertEquals(3, CatacombsRewardChest.availableChests(CatacombsFloor.FLOOR_ONE, 229, 2).size());
        assertEquals(4, CatacombsRewardChest.availableChests(CatacombsFloor.FLOOR_ONE, 230, 2).size());
        assertEquals(5, CatacombsRewardChest.availableChests(CatacombsFloor.FLOOR_ONE, 300, 2).size());
    }

    @Test
    void lootStaysInsideTheChestTableAndKeepsGuaranteedEssence() {
        Random random = new Random(1);
        for (int index = 0; index < 2_000; index++) {
            List<CatacombsLoot.Reward> wood = CatacombsLoot.roll(CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, CatacombsRewardChest.WOOD, false, random);
            assertTrue(wood.stream().noneMatch(reward -> reward.id().startsWith("BONZO") || reward.addedCost() > 0));
            assertTrue(amount(wood, CatacombsLoot.UNDEAD_ESSENCE) >= 3);
            assertTrue(amount(wood, CatacombsLoot.WITHER_ESSENCE) >= 4);

            List<CatacombsLoot.Reward> obsidian = CatacombsLoot.roll(CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, CatacombsRewardChest.OBSIDIAN, true, random);
            assertEquals(obsidian.size(), obsidian.stream().map(CatacombsLoot.Reward::id).distinct().count());
            assertTrue(amount(obsidian, CatacombsLoot.UNDEAD_ESSENCE) < 15 + 10);
        }
    }

    @Test
    void masterSkullsOnlyComeFromTheObsidianChestOfMasterMode() {
        Random random = new Random(1);
        int rolls = 50_000;
        assertEquals(0.03529, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_1", rolls, random), 0.004);
        assertEquals(0.4957, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, CatacombsRewardChest.OBSIDIAN, "ENCHANTMENT_REJUVENATE_1", rolls, random), 0.01);
        assertEquals(0.1737, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, CatacombsRewardChest.EMERALD, "NECROMANCER_BROOCH", rolls, random), 0.01);
        assertEquals(0.4207, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, CatacombsRewardChest.DIAMOND, "ENCHANTMENT_REJUVENATE_1", rolls, random), 0.01);
        assertEquals(0, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, CatacombsRewardChest.EMERALD, "MASTER_SKULL_TIER_1", 5_000, random));
        assertEquals(0, share(CatacombsFloor.FLOOR_ONE, CatacombsMode.NORMAL, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_1", 5_000, random));
    }

    @Test
    void floorTwoChestsMatchThePublishedDropChances() {
        Random random = new Random(1);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.WOOD, "ENCHANTMENT_FEATHER_FALLING_6", 0.31496, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.GOLD, "SCARFS_STUDIES", 0.0103, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.DIAMOND, "ENCHANTMENT_ULTIMATE_WISE_1", 0.23516, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.EMERALD, "ENCHANTMENT_REJUVENATE_1", 0.48233, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.OBSIDIAN, "STONE_BLADE", 0.03225, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.OBSIDIAN, "ADAPTIVE_BELT", 0.06462, random);
        assertFloorTwo(CatacombsMode.NORMAL, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_2", 0, random);
        assertFloorTwo(CatacombsMode.MASTER, CatacombsRewardChest.DIAMOND, "ENCHANTMENT_REJUVENATE_1", 0.43867, random);
        assertFloorTwo(CatacombsMode.MASTER, CatacombsRewardChest.EMERALD, "ENCHANTMENT_COMBO_1", 0.18605, random);
        assertFloorTwo(CatacombsMode.MASTER, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_2", 0.05881, random);
    }

    @Test
    void floorThreeChestsMatchThePublishedDropChances() {
        Random random = new Random(1);
        CatacombsMode normal = CatacombsMode.NORMAL;
        CatacombsMode master = CatacombsMode.MASTER;
        assertFloorThree(normal, CatacombsRewardChest.WOOD, "NECROMANCER_BROOCH", 0.01694, random);
        assertFloorThree(master, CatacombsRewardChest.WOOD, "ENCHANTMENT_FEATHER_FALLING_6", 0.2966, random);
        assertFloorThree(normal, CatacombsRewardChest.DIAMOND, "ADAPTIVE_HELMET", 0.0129, random);
        assertFloorThree(normal, CatacombsRewardChest.DIAMOND, "SUSPICIOUS_VIAL", 0.03225, random);
        assertFloorThree(normal, CatacombsRewardChest.DIAMOND, "ENCHANTMENT_WISDOM_1", 0.26812, random);
        assertFloorThree(master, CatacombsRewardChest.DIAMOND, "ENCHANTMENT_REJUVENATE_1", 0.38479, random);
        assertFloorThree(normal, CatacombsRewardChest.EMERALD, "ENCHANTMENT_COMBO_1", 0.14219, random);
        assertFloorThree(normal, CatacombsRewardChest.EMERALD, "NECROMANCER_BROOCH", 0.07503, random);
        assertFloorThree(master, CatacombsRewardChest.EMERALD, "ENCHANTMENT_REJUVENATE_2", 0.14277, random);
        assertFloorThree(master, CatacombsRewardChest.EMERALD, "ENCHANTMENT_BANK_1", 0.30572, random);
        assertFloorThree(normal, CatacombsRewardChest.OBSIDIAN, "ADAPTIVE_CHESTPLATE", 0.01162, random);
        assertFloorThree(normal, CatacombsRewardChest.OBSIDIAN, "FUMING_POTATO_BOOK", 0.06068, random);
        assertFloorThree(normal, CatacombsRewardChest.OBSIDIAN, "HOT_POTATO_BOOK", 0.11478, random);
        assertFloorThree(normal, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_3", 0, random);
        assertFloorThree(master, CatacombsRewardChest.OBSIDIAN, "FIRST_MASTER_STAR", 0.02564, random);
        assertFloorThree(master, CatacombsRewardChest.OBSIDIAN, "MASTER_SKULL_TIER_3", 0.07689, random);
        assertFloorThree(master, CatacombsRewardChest.OBSIDIAN, "ENCHANTMENT_LAST_STAND_1", 0.29344, random);
    }

    @Test
    void floorThreeWantsHalfTheSecretsAndNeverRevivesGhosts() {
        CatacombsFloorDefinition normal = CatacombsAPI.floor(CatacombsFloor.FLOOR_THREE, CatacombsMode.NORMAL);
        CatacombsFloorDefinition master = CatacombsAPI.floor(CatacombsFloor.FLOOR_THREE, CatacombsMode.MASTER);
        assertEquals(0.5, normal.rules().requiredSecretRatio());
        assertEquals(600, normal.rules().speedScoreSeconds());
        assertEquals(5, normal.requiredLevel());
        assertEquals(28, master.requiredLevel());
        for (CatacombsFloorDefinition floor : List.of(normal, master)) {
            assertTrue(floor.playable());
            assertEquals(1, floor.trapRooms());
            assertFalse(floor.rules().automaticGhostRevive());
        }
    }

    private static void assertFloorTwo(CatacombsMode mode, CatacombsRewardChest chest, String id, double chance, Random random) {
        assertEquals(chance, share(CatacombsFloor.FLOOR_TWO, mode, chest, id, 50_000, random), 0.01, mode + " " + chest + " " + id);
    }

    private static void assertFloorThree(CatacombsMode mode, CatacombsRewardChest chest, String id, double chance, Random random) {
        assertEquals(chance, share(CatacombsFloor.FLOOR_THREE, mode, chest, id, 50_000, random), 0.01, mode + " " + chest + " " + id);
    }

    private static double share(CatacombsFloor floor, CatacombsMode mode, CatacombsRewardChest chest, String id, int rolls, Random random) {
        int hits = 0;
        for (int roll = 0; roll < rolls; roll++) {
            if (amount(CatacombsLoot.roll(floor, mode, chest, false, random), id) > 0) hits++;
        }
        return (double) hits / rolls;
    }

    @Test
    void masterModeWantsEverySecretInEightMinutes() {
        for (CatacombsFloorDefinition floor : CatacombsAPI.floors()) {
            if (floor.mode() != CatacombsMode.MASTER) continue;
            assertEquals(1, floor.rules().requiredSecretRatio());
            assertEquals(switch (floor.floor()) {
                case FLOOR_SIX -> 600;
                case FLOOR_SEVEN -> 840;
                default -> 480;
            }, floor.rules().speedScoreSeconds());
        }
    }

    private static int amount(List<CatacombsLoot.Reward> rewards, String id) {
        return rewards.stream().filter(reward -> reward.id().equals(id)).mapToInt(CatacombsLoot.Reward::amount).sum();
    }
}
