package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.lang.reflect.Field;
import java.util.List;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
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
        BossFight.hit(other, 1_000_000, DamageType.PLAYER_ATTACK);

        assertEquals(5, ability().frenzy().stacks());
        fight.hit(1_000_000);
        assertEquals(59_800_000F, fight.boss.getHealth());
        assertEquals(3, council().chiefs().size());
        fight.ticks(301);
        assertEquals(4, council().chiefs().size());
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
