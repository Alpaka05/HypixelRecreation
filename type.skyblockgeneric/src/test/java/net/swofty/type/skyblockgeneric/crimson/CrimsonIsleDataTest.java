package net.swofty.type.skyblockgeneric.crimson;

import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CrimsonIsleDataTest {
    @Test
    void progressSurvivesSerialization() {
        CrimsonIsleData data = new CrimsonIsleData();
        data.join(CrimsonFaction.BARBARIAN);
        data.changeReputation(CrimsonFaction.BARBARIAN, 3_050);
        data.startDay(20_000);
        FactionQuest quest = new FactionQuest(FactionQuestCategory.FETCH, FactionQuestRank.B,
                CrimsonFaction.BARBARIAN, "MYCELIUM", 256);
        quest.setProgress(256);
        quest.setClaimed(true);
        data.getQuests().add(quest);
        data.getMinibossesToday().add("Ashfang");
        data.getNpcCooldowns().put("POMTAIR", 123_456_789_012L);
        data.setRequestedFlower("ENCHANTED_POPPY");
        data.recordDojoScore(DojoTest.FORCE, 850);
        data.getClaimedBelts().add(DojoBelt.WHITE);

        DatapointCrimsonIsle datapoint = new DatapointCrimsonIsle("crimson_isle", data);
        CrimsonIsleData restored = datapoint.getSerializer().deserialize(datapoint.getSerializer().serialize(data));

        assertEquals(CrimsonFaction.BARBARIAN, restored.getFaction());
        assertEquals(ReputationTier.TRUSTED, restored.getTier(CrimsonFaction.BARBARIAN));
        assertEquals(data.getJoinedFactions(), restored.getJoinedFactions());
        assertEquals(20_000, restored.getDay());
        assertEquals(1, restored.getQuests().size());
        assertEquals("MYCELIUM", restored.getQuests().getFirst().getTarget());
        assertTrue(restored.getQuests().getFirst().isComplete());
        assertTrue(restored.getQuests().getFirst().isClaimed());
        assertEquals(data.getMinibossesToday(), restored.getMinibossesToday());
        assertEquals(data.getNpcCooldowns(), restored.getNpcCooldowns());
        assertEquals("ENCHANTED_POPPY", restored.getRequestedFlower());
        assertEquals(850, restored.getDojoScore(DojoTest.FORCE));
        assertEquals(data.getClaimedBelts(), restored.getClaimedBelts());
    }

    @Test
    void newPlayersHaveNoFactionAndSurviveSerialization() {
        DatapointCrimsonIsle datapoint = new DatapointCrimsonIsle("crimson_isle");
        CrimsonIsleData restored = datapoint.getSerializer()
                .deserialize(datapoint.getSerializer().serialize(datapoint.getValue()));

        assertNull(restored.getFaction());
        assertNull(restored.getRequestedFlower());
        assertEquals(ReputationTier.NEUTRAL, restored.getTier(CrimsonFaction.MAGE));
    }

    @Test
    void reputationNeverDropsBelowZeroAndIsKeptPerFaction() {
        CrimsonIsleData data = new CrimsonIsleData();
        data.changeReputation(CrimsonFaction.MAGE, 3);

        assertEquals(-3, data.changeReputation(CrimsonFaction.MAGE, -5));
        assertEquals(0, data.getReputation(CrimsonFaction.MAGE));

        data.join(CrimsonFaction.MAGE);
        data.changeReputation(CrimsonFaction.MAGE, 1_000);
        data.join(CrimsonFaction.BARBARIAN);
        assertEquals(1_000, data.getReputation(CrimsonFaction.MAGE));
        assertEquals(0, data.getReputation(CrimsonFaction.BARBARIAN));
    }

    @Test
    void newDayClearsQuestsAndMinibosses() {
        CrimsonIsleData data = new CrimsonIsleData();
        data.startDay(1);
        data.getQuests().add(new FactionQuest(FactionQuestCategory.DOJO, FactionQuestRank.D,
                CrimsonFaction.MAGE, "FORCE", 1));
        data.getMinibossesToday().add("Ashfang");

        assertFalse(data.startDay(1));
        assertEquals(1, data.getQuests().size());
        assertTrue(data.startDay(2));
        assertTrue(data.getQuests().isEmpty());
        assertTrue(data.getMinibossesToday().isEmpty());
    }

    @Test
    void tierThresholdsAndDiscounts() {
        assertEquals(ReputationTier.NEUTRAL, ReputationTier.of(999));
        assertEquals(ReputationTier.FRIENDLY, ReputationTier.of(1_000));
        assertEquals(ReputationTier.HERO, ReputationTier.of(50_000));
        assertEquals(637_500, ReputationTier.HONORED.applyDiscount(750_000));
    }

    @Test
    void onlyBestDojoScoreCountsTowardsTheBelt() {
        CrimsonIsleData data = new CrimsonIsleData();
        assertTrue(data.isDojoTestUnlocked(DojoTest.FORCE));
        assertFalse(data.isDojoTestUnlocked(DojoTest.STAMINA));

        assertTrue(data.recordDojoScore(DojoTest.FORCE, 1_100));
        assertFalse(data.recordDojoScore(DojoTest.FORCE, 400));

        assertEquals(1_100, data.getTotalDojoScore());
        assertEquals(DojoBelt.YELLOW, DojoBelt.of(data.getTotalDojoScore()));
        assertEquals(DojoRank.S, DojoRank.of(data.getDojoScore(DojoTest.FORCE)));
        assertTrue(data.isDojoTestUnlocked(DojoTest.STAMINA));
        assertFalse(data.isDojoTestUnlocked(DojoTest.MASTERY));
    }
}
