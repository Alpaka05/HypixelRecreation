package net.swofty.type.dwarvenmines.commission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommissionsTest {

    @ParameterizedTest
    @CsvSource({
            "1, false, false, 100, 500", "2, false, false, 200, 500", "3, false, false, 400, 500",
            "9, false, true, 1300, 500", "10, true, false, 0, 1000", "10, true, true, 0, 2600"
    })
    void rewardsFollowTheHeartOfTheMountainTier(int tier, boolean maxed, boolean daily, int experience, int powder) {
        CommissionReward reward = CommissionReward.calculate(tier, maxed, daily);

        assertEquals(experience, reward.hotmXp());
        assertEquals(powder, reward.mithrilPowder());
        assertTrue(reward.miningXp() >= 5_000 && reward.miningXp() <= 10_000);
    }

    @Test
    void onlyOffersCommissionsThatCanBeCompletedWithoutMappedRegions() {
        List<String> available = Stream.concat(Commissions.CONSISTENT.stream(), Commissions.SITUATIONAL.stream())
                .filter(Commissions::isAvailable).map(commission -> commission.name).toList();

        assertEquals(List.of("Mithril Miner", "Titanium Miner", "Goblin Raid", "Elusive Goblin Slayer",
                "2x Mithril Powder Collector"), available);
    }
}
