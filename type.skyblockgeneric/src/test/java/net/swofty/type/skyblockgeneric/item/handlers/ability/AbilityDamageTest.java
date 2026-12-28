package net.swofty.type.skyblockgeneric.item.handlers.ability;

import net.minestom.server.coordinate.Vec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbilityDamageTest {
    private static final Vec SOUTH = new Vec(0, 0, 1);

    @Test
    void intelligenceAndAbilityDamageMultiplyTheBaseDamage() {
        assertEquals(10_000, AbilityDamage.initial(10_000, 0.3, 0, 0), 1e-6);
        assertEquals(10_000 * 4 * 1.5, AbilityDamage.initial(10_000, 0.3, 1000, 50), 1e-6);
    }

    @Test
    void defenseReducesDamageButNeverRaisesIt() {
        assertEquals(500, AbilityDamage.afterDefense(1000, 100), 1e-6);
        assertEquals(1000, AbilityDamage.afterDefense(1000, -50), 1e-6);
    }

    @Test
    void coneIsLimitedByLengthAndHalfTheAngleToEachSide() {
        assertTrue(AbilityDamage.isInCone(SOUTH, new Vec(2.8, 0, 5), 7.5, 60));
        assertFalse(AbilityDamage.isInCone(SOUTH, new Vec(3, 0, 5), 7.5, 60));
        assertFalse(AbilityDamage.isInCone(SOUTH, new Vec(0, 0, 8), 7.5, 60));
        assertFalse(AbilityDamage.isInCone(SOUTH, new Vec(0, 0, -5), 7.5, 60));
    }

    @Test
    void cleaveWeakensWithDistance() {
        assertEquals(0.5, WeaponPassives.cleaveShare(0), 1e-6);
        assertEquals(0.4, WeaponPassives.cleaveShare(3), 1e-6);
    }
}
