package net.swofty.type.skyblockgeneric.data.datapoints;

import net.swofty.dungeons.catacombs.CatacombsFloor;
import net.swofty.dungeons.catacombs.CatacombsMode;
import net.swofty.dungeons.catacombs.classes.DungeonClassType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatapointDungeonsTest {
    @Test
    void completionsOfBothModesSurviveSaving() {
        DatapointDungeons.DungeonData data = new DatapointDungeons.DungeonData();
        data.complete(CatacombsFloor.FLOOR_ONE, DungeonClassType.MAGE, 80, 0);
        data.complete(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, DungeonClassType.MAGE, 100, 100, 0);
        data.complete(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER, DungeonClassType.MAGE, 100, 100, 0);

        DatapointDungeons saved = new DatapointDungeons("dungeons", data);
        DatapointDungeons loaded = new DatapointDungeons("dungeons");
        loaded.deserializeValue(saved.getSerializedValue());
        assertEquals(1, loaded.getValue().completions(CatacombsFloor.FLOOR_ONE));
        assertEquals(2, loaded.getValue().completions(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER));
    }

    @Test
    void profilesFromBeforeMasterModeStillLoad() {
        DatapointDungeons loaded = new DatapointDungeons("dungeons");
        loaded.deserializeValue("{\"catacombsXp\":50,\"completions\":{\"ENTRANCE\":3}}");
        assertEquals(3, loaded.getValue().completions(CatacombsFloor.ENTRANCE));
        assertEquals(0, loaded.getValue().completions(CatacombsFloor.FLOOR_ONE, CatacombsMode.MASTER));
    }
}
