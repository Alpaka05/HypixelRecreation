package net.swofty.type.dungeonhub.race;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DungeonHubRaceTest {
    @Test
    void everyRaceHasItsOwnBestTimeAndFourFallingObjectives() {
        Set<String> ids = new HashSet<>();
        for (DungeonHubRace.Course course : DungeonHubRace.Course.values()) {
            for (DungeonHubRace.Setting setting : DungeonHubRace.Setting.values()) {
                for (boolean runback : List.of(false, true)) {
                    DungeonHubRace race = (DungeonHubRace) DungeonHubRaces.get(course, setting, runback).getRace();
                    assertSame(course, race.getCourse());
                    assertSame(setting, race.getSetting());
                    assertEquals(runback, race.isRunback());
                    assertTrue(ids.add(race.getId()));
                    List<Integer> objectives = race.getObjectives();
                    assertEquals(4, objectives.size());
                    for (int i = 1; i < 4; i++) assertTrue(objectives.get(i) < objectives.get(i - 1), race.getId());
                }
            }
        }
    }

    @Test
    void countsTheObjectivesATimeBeats() {
        DungeonHubRace race = new DungeonHubRace(DungeonHubRace.Course.CRYSTAL_CORE, DungeonHubRace.Setting.NOTHING, false);
        assertEquals(0, race.completedObjectives(Long.MAX_VALUE));
        assertEquals(1, race.completedObjectives(100_000));
        assertEquals(3, race.completedObjectives(45_001));
        assertEquals(4, race.completedObjectives(45_000));
    }

    @Test
    void settingsDecideWhatIsAllowed() {
        DungeonHubRace.Course course = DungeonHubRace.Course.CRYSTAL_CORE;
        assertTrue(new DungeonHubRace(course, DungeonHubRace.Setting.ANYTHING, false).allowsAbility("ENDER_WARP"));
        assertFalse(new DungeonHubRace(course, DungeonHubRace.Setting.NO_PEARLS, false).allowsAbility("ENDER_WARP"));
        assertTrue(new DungeonHubRace(course, DungeonHubRace.Setting.NO_PEARLS, false).allowsAbility("INSTANT_TRANSMISSION"));
        assertFalse(new DungeonHubRace(course, DungeonHubRace.Setting.NO_ABILITIES, false).allowsAbility("INSTANT_TRANSMISSION"));
        assertTrue(new DungeonHubRace(course, DungeonHubRace.Setting.NO_ABILITIES, false).allowsGrapplingHook());
        assertFalse(new DungeonHubRace(course, DungeonHubRace.Setting.NOTHING, false).allowsGrapplingHook());
    }
}
