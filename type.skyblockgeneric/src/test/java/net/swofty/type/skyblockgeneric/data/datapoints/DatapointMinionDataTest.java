package net.swofty.type.skyblockgeneric.data.datapoints;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatapointMinionDataTest {

    @ParameterizedTest
    @CsvSource({"0,5", "4,5", "5,6", "14,6", "15,7", "30,8", "299,18", "300,19", "349,19", "350,20", "699,26", "700,27", "900,27"})
    void uniqueCraftsUnlockSlots(int crafts, int slots) {
        DatapointMinionData.ProfileMinionData data = new DatapointMinionData.ProfileMinionData(new ArrayList<>());
        for (int craft = 0; craft < crafts; craft++) data.addCraft("MINION_" + craft / 12, craft % 12 + 1);

        assertEquals(crafts, data.getUniqueMinions());
        assertEquals(slots, data.getSlots());
    }

    @Test
    void craftingTheSameTierAgainDoesNotCount() {
        DatapointMinionData.ProfileMinionData data = new DatapointMinionData.ProfileMinionData(new ArrayList<>());
        data.addCraft("COBBLESTONE", 1);
        data.addCraft("COBBLESTONE", 1);
        data.addCraft("COBBLESTONE", 2);

        assertEquals(2, data.getUniqueMinions());
    }
}
