package net.swofty.type.skyblockgeneric.data;

import net.swofty.type.generic.data.datapoints.DatapointMapStringLong;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatapointMapStringLongTest {
    @Test
    void smallAndLargeNumbersAreStillLongsAfterLoading() {
        DatapointMapStringLong datapoint = new DatapointMapStringLong("race_best_time");
        datapoint.deserializeValue("{\"race\":25000,\"bid\":25000000000}");
        long race = datapoint.getValue().get("race");
        long bid = datapoint.getValue().get("bid");
        assertEquals(25_000, race);
        assertEquals(25_000_000_000L, bid);
    }
}
