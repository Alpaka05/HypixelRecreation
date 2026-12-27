package net.swofty.type.skyblockgeneric.slayer.enderman;

import java.util.UUID;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob.Kind;
import net.swofty.type.skyblockgeneric.slayer.SlayerQuest;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoidgloomMechanicsTest {
    @Test
    void everyHeadDoublesTheOthersAndTheySilenceTheBossOnceStronger() {
        VoidgloomTier tier = VoidgloomTier.of(SlayerTier.III);

        assertEquals(600, tier.fixationDamage(1));
        assertEquals(2_400, tier.fixationDamage(2));
        assertEquals(7_200, tier.fixationDamage(3));
        assertEquals(7_650, tier.meleeDamage(7_650, 3));
        assertEquals(0, tier.meleeDamage(7_650, 4));
        assertEquals(19_200, tier.dissonanceDamage(7_650, 4));
        assertEquals(3_060, tier.dissonanceDamage(7_650, 0), 1e-9);
        assertEquals(0, VoidgloomTier.of(SlayerTier.I).dissonanceDamage(800, 0));
    }

    @Test
    void glyphBreaksOnlyForSomebodyNextToIt() {
        Vec beacon = new Vec(10, 64, -5);

        assertTrue(YangGlyph.isTouching(new Pos(10.5, 65, -4.5), beacon));
        assertTrue(YangGlyph.isTouching(new Pos(9.1, 64, -5.9), beacon));
        assertFalse(YangGlyph.isTouching(new Pos(12.1, 64, -4.5), beacon));
        assertFalse(YangGlyph.isTouching(new Pos(10.5, 68, -4.5), beacon));
    }

    @Test
    void headHasToBeLookedAtDirectly() {
        Pos eye = new Pos(0, 65, 0);

        assertTrue(NukekubiFixation.isLookingAt(eye, new Vec(0, 0, 1), new Vec(0.3, 65.2, 8)));
        assertFalse(NukekubiFixation.isLookingAt(eye, new Vec(0, 0, 1), new Vec(2, 65, 8)));
        assertFalse(NukekubiFixation.isLookingAt(eye, new Vec(0, 0, 1), new Vec(0, 65, -8)));
    }

    @Test
    void beamsStartAtTheCardinalDirectionsAndTurnClockwise() {
        for (Vec cardinal : new Vec[]{new Vec(0, 0, 10), new Vec(0, 0, -10), new Vec(10, 0, 0), new Vec(-10, 0, 0)}) {
            assertTrue(BrokenHeartRadiation.touchesBeam(cardinal, 0, 1));
        }
        Vec southWest = new Vec(-7, 0, 7);
        assertFalse(BrokenHeartRadiation.touchesBeam(southWest, 0, 2));
        assertTrue(BrokenHeartRadiation.touchesBeam(southWest, 44, 46));
        assertFalse(BrokenHeartRadiation.touchesBeam(new Vec(0, 0, 21), 0, 1));
        assertFalse(BrokenHeartRadiation.touchesBeam(new Vec(0, 4, 10), 0, 1));

        double turn = BrokenHeartRadiation.angle(BrokenHeartRadiation.BEAM_TICKS);
        assertTrue(turn > 180 && turn < 270);
    }

    @Test
    void alignedDamageIsSpreadOverThreeSeconds() {
        DelayedDamage damage = new DelayedDamage();

        assertEquals(100, damage.absorb(400));
        assertEquals(100, damage.release());
        assertEquals(100, damage.absorb(400));
        assertEquals(500F / 3F, damage.release(), 0.01);
        assertEquals(500F / 3F, damage.release(), 0.01);
        assertEquals(500F / 3F, damage.release(), 0.01);
        assertTrue(damage.isEmpty());
        assertEquals(0, damage.release());
    }

    @Test
    void miniBossesNeedNineteenPercentOfTheQuestBetweenThem() {
        UUID player = UUID.randomUUID();

        assertNull(roll(player, SlayerTier.II, 6_000, 0));
        assertNull(roll(player, SlayerTier.IV, 1_000, 0));
        assertEquals(Kind.VOIDCRAZED_MANIAC, roll(player, SlayerTier.IV, 5_000, 0));
        assertNull(roll(player, SlayerTier.IV, 9_000, 60_000));
        assertEquals(Kind.VOIDCRAZED_MANIAC, roll(player, SlayerTier.IV, 9_180, 60_000));
        assertEquals(Kind.VOIDLING_DEVOTEE, roll(UUID.randomUUID(), SlayerTier.III, 5_000, 0));

        SlayerQuest quest = quest(SlayerTier.IV, 5_000);
        assertNull(VoidlingMiniBosses.roll(UUID.randomUUID(), quest, 22_000, false, 0, () -> 0.25));
        assertEquals(Kind.VOIDLING_RADICAL,
            VoidlingMiniBosses.roll(UUID.randomUUID(), quest, 22_000, true, 0, () -> 0.25));
    }

    private static Kind roll(UUID player, SlayerTier tier, int combatXp, long now) {
        return VoidlingMiniBosses.roll(player, quest(tier, combatXp), 22_000, false, now, () -> 0);
    }

    private static SlayerQuest quest(SlayerTier tier, int combatXp) {
        return new SlayerQuest(SlayerType.VOIDGLOOM_SERAPH, tier, 1L, combatXp, false, null);
    }
}
