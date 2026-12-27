package net.swofty.dungeons.catacombs;

import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import net.swofty.dungeons.catacombs.loot.CatacombsRewardChest;
import net.swofty.dungeons.catacombs.loot.FloorOneLoot;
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
            List<FloorOneLoot.Reward> wood = FloorOneLoot.roll(CatacombsRewardChest.WOOD, false, random);
            assertTrue(wood.stream().noneMatch(reward -> reward.id().startsWith("BONZO") || reward.addedCost() > 0));
            assertTrue(amount(wood, FloorOneLoot.UNDEAD_ESSENCE) >= 3);
            assertTrue(amount(wood, FloorOneLoot.WITHER_ESSENCE) >= 4);

            List<FloorOneLoot.Reward> obsidian = FloorOneLoot.roll(CatacombsRewardChest.OBSIDIAN, true, random);
            assertEquals(obsidian.size(), obsidian.stream().map(FloorOneLoot.Reward::id).distinct().count());
            assertTrue(amount(obsidian, FloorOneLoot.UNDEAD_ESSENCE) < 15 + 10);
        }
    }

    private static int amount(List<FloorOneLoot.Reward> rewards, String id) {
        return rewards.stream().filter(reward -> reward.id().equals(id)).mapToInt(FloorOneLoot.Reward::amount).sum();
    }
}
