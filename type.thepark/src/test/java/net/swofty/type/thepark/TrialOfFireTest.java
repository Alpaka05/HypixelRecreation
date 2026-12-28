package net.swofty.type.thepark;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.campfire.CampfireTrial;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrialOfFireTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void defenseReducesFourFifthsOfTheDamageAndTrueDefenseTheRest() {
        assertEquals(100, CampfireTrial.damage(100, 0, 0), 0.0001);
        assertEquals(60, CampfireTrial.damage(100, 100, 0), 0.0001);
        assertEquals(50, CampfireTrial.damage(100, 100, 100), 0.0001);
    }

    @Test
    void thirtyTrialsLeadToTheLastBadge() {
        assertEquals(30, TrialOfFire.TRIAL.trials());
        assertEquals(1, TrialOfFire.TRIAL.damagePerSecond(1));
        assertEquals(7_151, TrialOfFire.TRIAL.damagePerSecond(TrialOfFire.TRIAL.trials()));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_1, TrialOfFire.TRIAL.badgeFor(1));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_1, TrialOfFire.TRIAL.badgeFor(2));
        assertEquals(ItemType.CAMPFIRE_TALISMAN_29, TrialOfFire.TRIAL.badgeFor(TrialOfFire.TRIAL.trials()));
    }
}
