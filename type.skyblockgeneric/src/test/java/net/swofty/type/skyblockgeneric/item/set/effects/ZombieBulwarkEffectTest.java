package net.swofty.type.skyblockgeneric.item.set.effects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZombieBulwarkEffectTest {
    @Test
    void defenseGrowsWithKills() {
        assertEquals(0, ZombieBulwarkEffect.defenseFor(49));
        assertEquals(20, ZombieBulwarkEffect.defenseFor(50));
        assertEquals(90, ZombieBulwarkEffect.defenseFor(1_999));
        assertEquals(315, ZombieBulwarkEffect.defenseFor(900_000));
    }

    @Test
    void extraDefenseEqualsHavingHadItFromTheStart() {
        float reducedByOneHundred = 1_000F * 100 / 200;
        assertEquals(1_000F * 100 / 500, ZombieBulwarkEffect.withExtraDefense(reducedByOneHundred, 100, 300), 0.01F);
    }
}
