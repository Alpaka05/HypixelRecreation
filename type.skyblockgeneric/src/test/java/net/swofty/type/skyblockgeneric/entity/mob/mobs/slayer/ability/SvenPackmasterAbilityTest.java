package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.lang.reflect.Field;
import java.util.List;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.NameTagStand;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SvenPackmasterAbilityTest {
    private BossFight fight;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @AfterEach
    void end() {
        if (fight != null) fight.end();
    }

    @Test
    void fourPupsMakeTierFourImmuneUntilOneDies() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.IV, 10_000_000, 800);
        BossFight.hit(fight.boss, 1_000_000, DamageType.MAGIC);
        assertEquals(10_000_000F, fight.boss.getHealth());
        assertTrue(ability().isImmuneToRanged());

        fight.hit(9_000_000);
        assertEquals(5_000_000F, fight.boss.getHealth());
        fight.ticks(2);
        assertEquals(List.of(WolfBreed.values()), ability().pups().stream().map(AlphaWolfMob::breed).toList());

        fight.hit(1_000_000);
        assertEquals(5_000_000F, fight.boss.getHealth());

        BossFight.hit(ability().pups().getFirst(), 10_000_000, DamageType.PLAYER_ATTACK);
        assertEquals(3, ability().frenzy().stacks());
        fight.hit(1_000_000);
        assertEquals(4_750_000F, fight.boss.getHealth());
    }

    @Test
    void lowerTiersCallFewerPups() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.II, 500_000, 400);
        fight.hit(400_000);
        fight.ticks(2);
        assertEquals(List.of(WolfBreed.WARRIOR, WolfBreed.RANGER),
            ability().pups().stream().map(AlphaWolfMob::breed).toList());
        fight.hit(100_000);
        assertEquals(200_000F, fight.boss.getHealth());
    }

    @Test
    void smashingTakesHalfOfTheBloodfrenzy() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.III, 2_500_000, 600);
        ability().addFrenzy(fight.boss, 7);
        assertEquals(4, ability().smash(fight.boss));
        assertEquals(3, ability().frenzy().stacks());
        assertEquals(2.5, ability().frenzy().maulMultiplier());
        assertEquals(10, ability().frenzy().howlRadius());
        assertEquals(85, ability().frenzy().chargeIntervalTicks());
        assertEquals(0.025, ability().frenzy().speedBonus());
    }

    @Test
    void tierFiveIsOnlyVulnerableOutsideOfItsChiefs() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        assertEquals(List.of(MobType.ANIMAL, MobType.ARCANE), fight.boss.getMobTypes());
        assertEquals(4, council().chiefs().size());
        fight.hit(1_000_000);
        assertEquals(60_000_000F, fight.boss.getHealth());

        AlphaWolfMob possessed = council().possessed();
        assertNotNull(possessed);
        BossFight.hit(possessed, 600_000, DamageType.PLAYER_ATTACK);
        assertNotNull(council().possessed());
        BossFight.hit(possessed, 600_000, DamageType.PLAYER_ATTACK);
        assertNull(council().possessed());
        assertFalse(possessed.isDead());
        fight.hit(1_000_000);
        assertEquals(59_000_000F, fight.boss.getHealth());

        fight.ticks(101);
        assertNotNull(council().possessed());
        fight.hit(1_000_000);
        assertEquals(59_000_000F, fight.boss.getHealth());
    }

    @Test
    void killingAnotherChiefTriggersSpectrerush() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        AlphaWolfMob other = council().chiefs().stream().filter(chief -> !chief.isPossessed()).findFirst().orElseThrow();
        BossFight.hit(other, 8_000_000, DamageType.PLAYER_ATTACK);
        assertEquals("Vulnerable (5s) Protected (80%) 5 ", ability().timerPrefix());

        assertEquals(5, ability().frenzy().stacks());
        fight.hit(1_000_000);
        assertEquals(59_800_000F, fight.boss.getHealth());
        assertEquals(3, council().chiefs().size());
        fight.ticks(301);
        assertEquals(4, council().chiefs().size());
    }

    @Test
    void theNameTagOfThePackmasterSoulFloatsOverThePossessedChief() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        assertEquals("[Lv100] ☠ Packmaster Soul 60M/60M❤", tag(fight.boss, 1));
        assertEquals("Packmaster Soul", fight.boss.getProfile().displayName());

        fight.ticks(LeapingSlayerAbility.LEAP_TICKS + 1);
        AlphaWolfMob possessed = council().possessed();
        assertTrue(fight.boss.isInvisible());
        possessed.teleport(BossFight.START.add(6, 0, 6)).join();
        fight.ticks(1);
        for (int line = 1; line <= 3; line++) {
            Pos at = stand(fight.boss, line).getPosition();
            assertEquals(0, at.withY(0).distance(possessed.getPosition().withY(0)), 0.1);
            assertTrue(at.y() > stand(possessed, 3).getPosition().y());
        }

        BossFight.hit(possessed, 1_000_000, DamageType.PLAYER_ATTACK);
        assertFalse(fight.boss.isInvisible());
        assertTrue(fight.boss.getPassengers().contains(stand(fight.boss, 1)));
    }

    @Test
    void chiefsNameTheirOwnerAndAreStunnedWhenTheBossIsDrivenOut() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        AlphaWolfMob possessed = council().possessed();
        String name = possessed.breed().displayName();
        assertEquals("[Lv100] ☠ " + name + " 8M/8M❤", tag(possessed, 1));
        assertEquals("Tester's SLAYER BOSS", tag(possessed, 3));

        BossFight.hit(possessed, 1_000_000, DamageType.PLAYER_ATTACK);
        assertEquals("Vulnerable (5s) ", ability().timerPrefix());
        assertTrue(possessed.isStunned());
        assertEquals(1F, possessed.getHealth());
        assertEquals("[Lv100] ☠ " + name + " 0/8M❤", tag(possessed, 1));
        BossFight.hit(possessed, 8_000_000, DamageType.PLAYER_ATTACK);
        assertFalse(possessed.isDead());

        fight.ticks(101);
        assertFalse(possessed.isStunned());
        assertEquals(8_000_000F, possessed.getHealth());
        assertEquals("[Lv100] ☠ " + name + " 8M/8M❤", tag(possessed, 1));
    }

    @Test
    void dematerializedTheBossHidesAtOnceAndItsNameTagStillFollows() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        BossFight.hit(council().possessed(), 1_000_000, DamageType.PLAYER_ATTACK);
        fight.hit(25_000_000);
        assertFalse(fight.boss.isInvisible());

        while (council().possessed() == null) {
            fight.ticks(1);
        }
        assertTrue(fight.boss.isInvisible());
        fight.ticks(1);
        Pos tag = stand(fight.boss, 1).getPosition();
        assertEquals(0, tag.withY(0).distance(council().possessed().getPosition().withY(0)), 0.1);
    }

    @Test
    void possessesAgainOnceAChiefReturnsAfterAllOfThemDied() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        BossFight.hit(council().possessed(), 1_000_000, DamageType.PLAYER_ATTACK);
        fight.ticks(1);
        council().chiefs().forEach(AlphaWolfMob::recover);
        List.copyOf(council().chiefs()).forEach(chief -> BossFight.hit(chief, 8_000_000, DamageType.PLAYER_ATTACK));
        assertTrue(council().chiefs().isEmpty());

        fight.ticks(150);
        assertNull(council().possessed());
        fight.ticks(155);
        assertNotNull(council().possessed());
    }

    @Test
    void polterageStartsAtAThirdOfTheHealthAndEndsPossession() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.V, 60_000_000, 1_500);
        BossFight.hit(council().possessed(), 1_000_000, DamageType.PLAYER_ATTACK);
        fight.hit(50_000_000);
        assertEquals(20_000_000F, fight.boss.getHealth(), 2F);
        assertTrue(council().isPolterage());

        fight.ticks(400);
        assertNull(council().possessed());
        assertFalse(fight.boss.isInvisible());
        assertTrue(fight.boss.getPassengers().contains(stand(fight.boss, 1)));
        fight.hit(30_000_000);
        assertTrue(fight.boss.isDead());
        assertTrue(council().chiefs().isEmpty());
    }

    @Test
    void leapsLandNearTheirTarget() {
        fight = new BossFight(SlayerType.SVEN_PACKMASTER, SlayerTier.I, 10_000, 200);
        fight.ticks(5);
        fight.boss.setFrozen(true);
        Pos target = fight.boss.getPosition().add(10, 0, 0);
        LeapingSlayerAbility.leap(fight.boss, target);
        fight.ticks(LeapingSlayerAbility.LEAP_TICKS);
        assertEquals(0, fight.boss.getPosition().withY(0).distance(target.withY(0)), 0.5);
    }

    private NameTagStand stand(SkyBlockMob mob, int idAfterMob) {
        return (NameTagStand) fight.instance.getEntities().stream()
            .filter(entity -> entity.getEntityId() == mob.getEntityId() + idAfterMob).findFirst().orElseThrow();
    }

    private String tag(SkyBlockMob mob, int idAfterMob) {
        return PlainTextComponentSerializer.plainText()
            .serialize(stand(mob, idAfterMob).get(DataComponents.CUSTOM_NAME));
    }

    private SvenPackmasterAbility ability() {
        return (SvenPackmasterAbility) fight.boss.getAbility();
    }

    private AlphaCouncil council() {
        try {
            Field field = SvenPackmasterAbility.class.getDeclaredField("council");
            field.setAccessible(true);
            return (AlphaCouncil) field.get(ability());
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
