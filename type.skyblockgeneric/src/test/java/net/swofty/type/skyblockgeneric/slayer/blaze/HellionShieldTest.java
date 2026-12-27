package net.swofty.type.skyblockgeneric.slayer.blaze;

import net.swofty.type.skyblockgeneric.slayer.blaze.HellionShield.Outcome;
import net.swofty.type.skyblockgeneric.utility.HitType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HellionShieldTest {
    @Test
    void bossShieldMovesOnEveryEightCorrectStrikes() {
        HellionShield shield = HellionShield.boss();
        for (Attunement expected : new Attunement[]{Attunement.ASHEN, Attunement.SPIRIT, Attunement.AURIC,
            Attunement.CRYSTAL, Attunement.ASHEN}) {
            assertEquals(expected, shield.current());
            for (int hit = 1; hit < HellionShield.HITS_PER_SWITCH; hit++) {
                assertEquals(Outcome.PASSED, shield.strike(HitType.MELEE, expected));
                assertEquals(HellionShield.HITS_PER_SWITCH - hit, shield.hitsLeft());
            }
            assertEquals(Outcome.SWITCHED, shield.strike(HitType.MELEE, expected));
        }
    }

    @Test
    void onlyStrikesWithTheRightAttunementCount() {
        HellionShield shield = HellionShield.boss();
        assertEquals(Outcome.REDUCED, shield.strike(HitType.MELEE, Attunement.AURIC));
        assertEquals(Outcome.REDUCED, shield.strike(HitType.MELEE, null));
        assertEquals(Outcome.REDUCED, shield.strike(HitType.PROJECTILE, Attunement.ASHEN));
        assertEquals(Outcome.REDUCED, shield.strike(HitType.OTHER, Attunement.ASHEN));
        assertEquals(HellionShield.HITS_PER_SWITCH, shield.hitsLeft());
    }

    @Test
    void enchantmentDamagePassesWithoutCounting() {
        HellionShield shield = HellionShield.boss();
        assertEquals(Outcome.PASSED, shield.strike(HitType.ENCHANTMENT, null));
        assertEquals(HellionShield.HITS_PER_SWITCH, shield.hitsLeft());
    }

    @Test
    void daggerAbilitiesScaleAsDescribed() {
        assertEquals(3_000_000, BlazeDaggers.burningVengeance(3_000_000));
        assertEquals(25_000_000, BlazeDaggers.burningVengeance(90_000_000));
        assertEquals(400, BlazeDaggers.wraithDrain(5_000));
    }
}
