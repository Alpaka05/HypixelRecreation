package net.swofty.type.galatea;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TrialOfBlueFlamesTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void thirtyTrialsLeadToTheLastSoulBadge() {
        assertEquals(30, TrialOfBlueFlames.TRIAL.trials());
        assertEquals(300_000, TrialOfBlueFlames.TRIAL.damagePerSecond(30));
        assertEquals(ItemType.SOUL_CAMPFIRE_TALISMAN_1, TrialOfBlueFlames.TRIAL.badgeFor(1));
        assertEquals(ItemType.SOUL_CAMPFIRE_TALISMAN_29, TrialOfBlueFlames.TRIAL.badgeFor(30));
    }
}
