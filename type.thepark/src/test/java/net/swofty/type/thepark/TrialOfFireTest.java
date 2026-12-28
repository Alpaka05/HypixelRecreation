package net.swofty.type.thepark;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrialOfFireTest {
    @Test
    void defenseReducesFourFifthsOfTheDamageAndTrueDefenseTheRest() {
        assertEquals(100, TrialOfFire.damage(100, 0, 0), 0.0001);
        assertEquals(60, TrialOfFire.damage(100, 100, 0), 0.0001);
        assertEquals(50, TrialOfFire.damage(100, 100, 100), 0.0001);
    }

    @Test
    void thirtyTrialsLeadToTheLastBadge() {
        assertEquals(30, TrialOfFire.TRIALS);
        assertEquals(1, TrialOfFire.damagePerSecond(1));
        assertEquals(7_151, TrialOfFire.damagePerSecond(TrialOfFire.TRIALS));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_1, TrialOfFire.badgeFor(1));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_1, TrialOfFire.badgeFor(2));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_29, TrialOfFire.badgeFor(TrialOfFire.TRIALS));
    }
}
