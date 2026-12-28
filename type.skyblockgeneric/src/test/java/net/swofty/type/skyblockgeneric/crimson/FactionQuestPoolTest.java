package net.swofty.type.skyblockgeneric.crimson;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FactionQuestPoolTest {
    @ParameterizedTest
    @EnumSource(ReputationTier.class)
    void everyTierGeneratesFiveDistinctQuestsWithTheRanksOfThatTier(ReputationTier tier) {
        for (int seed = 0; seed < 200; seed++) {
            List<FactionQuest> quests = FactionQuestPool.generate(CrimsonFaction.MAGE, tier, _ -> true, new Random(seed));

            assertEquals(5, quests.size());
            assertEquals(5, quests.stream().map(FactionQuest::getTarget).distinct().count());
            assertEquals(tier.getDailyQuestRanks().stream().sorted().toList(),
                    quests.stream().map(FactionQuest::getRank).sorted().toList());
        }
    }

    @Test
    void unavailableMinibossesAreReplacedByFetchQuests() {
        for (int seed = 0; seed < 200; seed++) {
            List<FactionQuest> quests = FactionQuestPool.generate(
                    CrimsonFaction.BARBARIAN, ReputationTier.HERO, _ -> false, new Random(seed));

            assertEquals(5, quests.size());
            assertTrue(quests.stream().noneMatch(quest -> quest.getCategory() == FactionQuestCategory.MINIBOSS));
        }
    }

    @Test
    void fetchQuestsOnlyRequestItemsThatExist() {
        for (int seed = 0; seed < 200; seed++) {
            FactionQuestPool.generate(CrimsonFaction.MAGE, ReputationTier.HONORED, _ -> false, new Random(seed)).stream()
                    .filter(quest -> quest.getCategory() == FactionQuestCategory.FETCH)
                    .forEach(quest -> assertNotNull(ItemType.get(quest.getTarget())));
        }
    }

    @Test
    void highestTierIsWorthFourHundredReputationPerDay() {
        assertEquals(400, ReputationTier.HERO.getDailyQuestRanks().stream()
                .mapToInt(FactionQuestRank::getReputation).sum());
    }

    @Test
    void itemRewardsNeverContainUnknownItems() {
        for (FactionQuestCategory category : FactionQuestCategory.values()) {
            for (FactionQuestRank rank : FactionQuestRank.values()) {
                assertFalse(FactionQuestPool.itemRewards(category, rank).stream()
                        .anyMatch(reward -> ItemType.get(reward.itemId()) == null));
            }
        }
    }
}
