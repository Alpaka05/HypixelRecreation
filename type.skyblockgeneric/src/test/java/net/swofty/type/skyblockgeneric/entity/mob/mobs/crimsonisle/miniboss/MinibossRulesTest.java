package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinibossRulesTest {
    @Test
    void ranksDamagersAndAsksForAQuarterMillionDamage() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        MinibossDamageTally tally = new MinibossDamageTally();
        tally.add(second, 249_999);
        tally.add(first, 200_000);
        tally.add(first, 50_000);
        tally.add(first, -5);

        List<MinibossDamageTally.Entry> ranking = tally.ranking();
        assertEquals(first, ranking.getFirst().player());
        assertEquals(1, CrimsonMinibossMob.position(ranking, first));
        assertEquals(2, CrimsonMinibossMob.position(ranking, second));
        assertEquals(0, CrimsonMinibossMob.position(ranking, UUID.randomUUID()));
        assertTrue(tally.qualifiesForLoot(first));
        assertFalse(tally.qualifiesForLoot(second));
        assertEquals(499_999, tally.total());
    }

    @Test
    void respawnsTwoMinutesAfterTheKillButTheMagmaBossFollowsTheClock() {
        assertEquals(1_120_000, CrimsonMiniboss.BLADESOUL.nextSpawnAt(1_000_000));
        assertEquals(1_080_000, CrimsonMiniboss.MAGMA_BOSS.nextSpawnAt(1_000_000));
        assertEquals(1_200_000, CrimsonMiniboss.MAGMA_BOSS.nextSpawnAt(1_080_000));
    }

    @ParameterizedTest
    @EnumSource(CrimsonMiniboss.class)
    void spawnsInsideItsArena(CrimsonMiniboss boss) {
        assertTrue(boss.getArena().contains(boss.spawnColumn()));
    }

    @ParameterizedTest
    @EnumSource(CrimsonMiniboss.class)
    void alwaysDropsTwentyToThirtyFiveOfItsMaterial(CrimsonMiniboss boss) {
        ItemType material = switch (boss) {
            case BLADESOUL -> ItemType.COAL;
            case MAGE_OUTLAW -> ItemType.GLOWSTONE_DUST;
            case BARBARIAN_DUKE_X -> ItemType.PORKCHOP;
            case ASHFANG -> ItemType.BLAZE_ROD;
            case MAGMA_BOSS -> ItemType.MAGMA_CREAM;
        };
        for (int roll = 0; roll < 50; roll++) {
            int amount = CrimsonMinibossLoot.of(boss).roll(null, null).stream()
                    .filter(drop -> drop.getItemType() == material)
                    .mapToInt(SkyBlockLootTable.LootRecord::getAmount).sum();
            assertTrue(amount >= 20 && amount <= 35, () -> boss + " dropped " + amount);
        }
        assertTrue(CrimsonMinibossLoot.of(boss).getLootTableItems().contains(ItemType.CYCLAMEN_DYE));
    }

    @Test
    void soakMeterRaisesTheBonusWithEveryFillAndThenStops() {
        MagmaSoakMeter meter = new MagmaSoakMeter();
        assertEquals("<e><7>" + "▎".repeat(25), meter.bar());
        assertEquals(16_000_000, meter.absorb(16_000_000));
        assertEquals(0, meter.bonusPercent());
        assertEquals("<e>" + "▎".repeat(12) + "<7>" + "▎".repeat(13), meter.bar());

        meter.absorb(16_000_000);
        assertEquals(20, meter.bonusPercent());
        meter.absorb(32_000_000);
        assertEquals(25, meter.bonusPercent());
        assertEquals(32_000_000, meter.absorb(500_000_000));
        assertEquals(35, meter.bonusPercent());
        assertEquals(0, meter.absorb(1));
        assertEquals("<c>" + "▎".repeat(25), meter.bar());
    }

    @Test
    void bladesoulStaysInvincibleUntilItsMaximumDropsBelowTheLimit() {
        assertFalse(BladesoulMob.isInvincible(false, 100_000_000, 112_500_000));
        assertTrue(BladesoulMob.isInvincible(false, 100_000_001, 112_500_000));
        assertTrue(BladesoulMob.isInvincible(true, 40_000_000, 100_000_000));
        assertFalse(BladesoulMob.isInvincible(true, 40_000_000, 87_500_000));
    }

    @Test
    void dukeLeapsFasterAndMoreOftenWithLessHealth() {
        assertTrue(BarbarianDukeMob.leapInterval(0.2) < BarbarianDukeMob.leapInterval(1));
        assertTrue(BarbarianDukeMob.leapDuration(0.2) < BarbarianDukeMob.leapDuration(1));
    }

    @Test
    void magmaNumbersFollowTheDamageDealt() {
        assertEquals(2, MagmaBossMob.glaresFor(0));
        assertEquals(7, MagmaBossMob.glaresFor(1));
        assertEquals(1, MagmaBossMob.SplitMagma.damageMultiplier(0));
        assertEquals(6, MagmaBossMob.SplitMagma.damageMultiplier(3));
        assertEquals(14, MagmaBossMob.SplitMagma.damageMultiplier(30));
        assertTrue(MagmaBossMob.fleeSize(0.1) < MagmaBossMob.fleeSize(1));
        assertTrue(MagmaBossMob.fleeSpeed(0.1) > MagmaBossMob.fleeSpeed(1));
    }

    @Test
    void leapsStartAndEndOnTheGround() {
        Leap leap = new Leap(new Pos(0, 10, 0), new Pos(10, 12, -4), 8, 20);
        assertEquals(new Pos(0, 10, 0), leap.at(0));
        assertEquals(new Pos(5, 19, -2), leap.at(10));
        assertEquals(new Pos(10, 12, -4), leap.at(50));
    }
}
