package net.swofty.type.skyblockgeneric.mission.missions.crimsonisle;

import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MissionTalkToVillagersTest {
    private final Map<String, Object> customData = new HashMap<>();

    @Test
    void numbersConversationsPerTown() {
        assertEquals(1, visit(Town.SCARLETON, "Arba"));
        assertEquals(2, visit(Town.SCARLETON, "Lys"));
        assertEquals(1, visit(Town.DRAGONTAIL, "An"));
        assertEquals(3, visit(Town.SCARLETON, "Ulyn"));
    }

    @Test
    void ignoresVillagersAlreadySpokenTo() {
        visit(Town.SCARLETON, "Arba");
        assertEquals(0, visit(Town.SCARLETON, "Arba"));
        assertEquals(2, visit(Town.SCARLETON, "Lys"));
    }

    @Test
    void ignoresFurtherVillagersOnceATownIsDone() {
        for (String villager : List.of("Arba", "Lys", "Ulyn", "Colore")) visit(Town.SCARLETON, villager);
        assertEquals(0, visit(Town.SCARLETON, "Offea"));
        assertEquals(1, visit(Town.DRAGONTAIL, "An"));
    }

    @Test
    void continuesFromStoredImmutableData() {
        customData.put(Town.DRAGONTAIL.name(), List.of("An", "Jine"));
        assertEquals(0, visit(Town.DRAGONTAIL, "An"));
        assertEquals(3, visit(Town.DRAGONTAIL, "Porc"));
    }

    @Test
    void finishesAfterFourVillagersFromEachTown() {
        assertEquals(8, new MissionTalkToVillagers().getMaxProgress());
    }

    private int visit(Town town, String villager) {
        return MissionTalkToVillagers.recordVisit(customData, town, villager);
    }
}
