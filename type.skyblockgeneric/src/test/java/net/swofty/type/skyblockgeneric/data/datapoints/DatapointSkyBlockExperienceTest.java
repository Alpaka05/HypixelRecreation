package net.swofty.type.skyblockgeneric.data.datapoints;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatapointSkyBlockExperienceTest {
    @Test
    void profilesWithRewardsOfRemovedCollectionTiersStillLoad() {
        DatapointSkyBlockExperience experience = new DatapointSkyBlockExperience("skyblock_experience");
        experience.deserializeValue("{\"values\":[\"collection-REDSTONE-15\"]}");

        assertEquals(0, experience.getValue().getTotalXP());
    }
}
