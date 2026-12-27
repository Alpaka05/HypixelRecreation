package net.swofty.type.skyblockgeneric.data.monogdb;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IslandDatabaseTest {

    @Test
    void structuredValuesSurviveStorage() {
        Map<String, Object> minions = Map.of("uuid", Map.of(
                "position", "3,100,36",
                "tier", 4,
                "lastAction", 1798416000000L,
                "mithrilInfusion", true,
                "itemsInMinion", List.of("{\"id\":\"COBBLESTONE\"},64")));
        List<Map<String, Object>> placements = List.of(Map.of("blockX", 1.5, "displayName", "Table"));

        assertEquals(minions, IslandDatabase.decode(IslandDatabase.encode(minions)));
        assertEquals(placements, IslandDatabase.decode(IslandDatabase.encode(placements)));
    }

    @Test
    void numbersKeepTheirType() {
        assertEquals(9.0, IslandDatabase.decode(IslandDatabase.encode(9.0)));
        assertEquals(1798416000000L, IslandDatabase.decode(IslandDatabase.encode(1798416000000L)));
    }

    @Test
    void valuesWrittenAsPlainTextAreNotMistakenForStructuredData() {
        assertEquals("{uuid={tier=1}}", IslandDatabase.decode("{uuid={tier=1}}"));
    }
}
