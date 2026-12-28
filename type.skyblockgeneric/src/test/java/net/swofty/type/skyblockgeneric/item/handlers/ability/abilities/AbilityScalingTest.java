package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AbilityScalingTest {
    @Test
    void midasStaffDamageGrowsWithThePricePaidUpToTheCap() {
        assertEquals(6_000, MoltenWaveAbility.damage(0, false));
        assertEquals(19_000, MoltenWaveAbility.damage(50_000_000, false));
        assertEquals(32_000, MoltenWaveAbility.damage(500_000_000, false));
        assertEquals(40_000, MoltenWaveAbility.damage(500_000_000, true));
    }

    @Test
    void extremeFocusCountsFullHundredsOfManaAndIsCapped() {
        assertEquals(0, ExtremeFocusAbility.damageReduction(99));
        assertEquals(0.02, ExtremeFocusAbility.damageReduction(299), 1e-9);
        assertEquals(0.5, ExtremeFocusAbility.nextHitBonus(299), 1e-9);
        assertEquals(0.2, ExtremeFocusAbility.damageReduction(5000), 1e-9);
        assertEquals(5, ExtremeFocusAbility.nextHitBonus(5000), 1e-9);
    }
}
