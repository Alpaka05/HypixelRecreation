package net.swofty.type.skyblockgeneric.crimson;

import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KuudraProgressDataTest {
    @Test
    void wavesCountForLowerTiersAndAreOptionalInOldProfiles() {
        CrimsonIsleData data = new CrimsonIsleData();
        data.recordKuudraWave(KuudraTier.HOT, 40);
        data.recordKuudraWave(KuudraTier.HOT, 12);
        data.recordKuudraWave(KuudraTier.BASIC, 20);
        DatapointCrimsonIsle datapoint = new DatapointCrimsonIsle("crimson_isle", data);
        String saved = datapoint.getSerializer().serialize(data);
        CrimsonIsleData loaded = datapoint.getSerializer().deserialize(saved);
        assertEquals(40, loaded.getHighestKuudraWave(KuudraTier.BASIC));
        assertEquals(0, loaded.getHighestKuudraWave(KuudraTier.BURNING));

        JSONObject old = new JSONObject(saved);
        old.remove("kuudraWaves");
        assertEquals(0, datapoint.getSerializer().deserialize(old.toString()).getHighestKuudraWave(KuudraTier.BASIC));
    }
}
