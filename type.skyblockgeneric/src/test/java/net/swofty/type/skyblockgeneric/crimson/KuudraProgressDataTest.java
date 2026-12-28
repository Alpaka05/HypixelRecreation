package net.swofty.type.skyblockgeneric.crimson;

import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent.Requirement;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent.Type;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KuudraProgressDataTest {
    @Test
    void completionsSurviveSavingAndAreOptionalInOldProfiles() {
        CrimsonIsleData data = new CrimsonIsleData();
        data.getKuudraCompletions().put(KuudraTier.BASIC, 3);
        data.getKuudraCompletions().put(KuudraTier.INFERNAL, 2);
        DatapointCrimsonIsle datapoint = new DatapointCrimsonIsle("crimson_isle", data);
        String saved = datapoint.getSerializer().serialize(data);
        assertEquals(3 + 2 * 5, datapoint.getSerializer().deserialize(saved).getKuudraCollection());

        JSONObject old = new JSONObject(saved);
        old.remove("kuudraCompletions");
        assertEquals(0, datapoint.getSerializer().deserialize(old.toString()).getKuudraCollection());
    }

    @Test
    void pendingKuudraRequirementsBecomeRealOnes() {
        Requirement basic = Requirement.parse(Type.PENDING, "", 0, "kuudra_tier=NONE");
        assertEquals(Type.KUUDRA_TIER, basic.type());
        assertEquals("Kuudra Basic Tier Completion", basic.display());
        assertEquals("Kuudra Infernal Tier Completion", Requirement.parse(Type.PENDING, "", 0, "kuudra_tier=INFERNAL").display());
        assertEquals(Type.PENDING, Requirement.parse(Type.PENDING, "", 0, "tier=6").type());
    }
}
