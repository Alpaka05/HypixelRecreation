package net.swofty.dungeons.catacombs;

import net.swofty.dungeons.DungeonRoomType;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan;
import net.swofty.dungeons.catacombs.generation.CatacombsFloorPlan.DoorType;
import net.swofty.dungeons.catacombs.puzzle.CatacombsPuzzle;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CatacombsFloorPlanTest {
    private static final List<CatacombsPuzzle> PUZZLES =
            List.of(CatacombsPuzzle.CREEPER_BEAMS, CatacombsPuzzle.THREE_WEIRDOS);

    @ParameterizedTest
    @EnumSource(CatacombsFloor.class)
    void everyLayoutCanBeCompleted(CatacombsFloor floor) {
        CatacombsFloorDefinition definition = CatacombsAPI.floor(floor, CatacombsMode.NORMAL);
        for (int seed = 0; seed < 300; seed++) {
            Random random = new Random(seed);
            CatacombsFloorPlan plan = CatacombsFloorPlan.of(
                    CatacombsAPI.generator(definition).generate(random), definition, PUZZLES, random);

            assertEquals(floor.dungeonSize().width() * floor.dungeonSize().height(),
                    plan.rooms().stream().mapToInt(room -> room.cells().size()).sum());
            assertEquals(2, plan.doors().stream().filter(door -> door.type() == DoorType.WITHER).count());
            assertEquals(1, plan.doors().stream().filter(door -> door.type() == DoorType.BLOOD).count());
            assertEquals(1, plan.doors().stream().filter(door -> door.type() == DoorType.ENTRANCE).count());
            assertEquals(definition.puzzleRooms(),
                    plan.rooms().stream().filter(room -> room.type() == DungeonRoomType.PUZZLE).count());

            List<CatacombsFloorPlan.Room> traps = plan.rooms().stream().filter(room -> room.type() == DungeonRoomType.TRAP).toList();
            assertEquals(definition.trapRooms(), traps.size());
            for (CatacombsFloorPlan.Room trap : traps) {
                assertEquals(1, plan.doors().stream().filter(door -> plan.roomAt(door.from()) == trap || plan.roomAt(door.to()) == trap).count());
                assertEquals(trap, plan.roomAt(plan.doorOf(trap).from()));
            }

            for (int stage = 1; stage <= 3; stage++) {
                Set<CatacombsFloorPlan.Room> open = plan.reachable(stage);
                assertFalse(plan.keyRooms(stage).isEmpty());
                assertTrue(open.containsAll(plan.keyRooms(stage)), "key room out of reach, seed " + seed);
                assertFalse(open.contains(plan.room(DungeonRoomType.BLOOD)));
            }
            assertEquals(new HashSet<>(plan.rooms()), plan.reachable(4));
        }
    }
}
