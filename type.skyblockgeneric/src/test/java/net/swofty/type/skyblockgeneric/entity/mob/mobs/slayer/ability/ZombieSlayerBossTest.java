package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.registry.RegistryKey;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMiniBossMob;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ZombieSlayerBossTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void onlyTierFiveIsTheAtonedHorrorAndShowsNoTier() {
        assertEquals("[Lv217] ☠ Revenant Horror IV 1.5M/1.5M❤", boss(SlayerTier.IV, 217, 1_500_000).buildNameTag().plain());
        assertEquals("[Lv377] ☠ Atoned Horror 10M/10M❤", boss(SlayerTier.V, 377, 10_000_000).buildNameTag().plain());
        assertEquals("Atoned Horror", boss(SlayerTier.V, 377, 10_000_000).getDisplayName());
        assertInstanceOf(RevenantHorrorAbility.class, boss(SlayerTier.IV, 217, 1_500_000).getAbility());
        assertInstanceOf(AtonedHorrorAbility.class, boss(SlayerTier.V, 377, 10_000_000).getAbility());
    }

    @Test
    void onlyTheAtonedHorrorIgnoresMagicDamage() {
        SlayerBossMob atoned = boss(SlayerTier.V, 377, 10_000_000);
        hit(atoned, DamageType.MAGIC, 1_000_000F);
        assertEquals(10_000_000F, atoned.getHealth());
        hit(atoned, DamageType.PLAYER_ATTACK, 1_000_000F);
        assertEquals(9_000_000F, atoned.getHealth());

        SlayerBossMob revenant = boss(SlayerTier.IV, 217, 1_500_000);
        hit(revenant, DamageType.MAGIC, 500_000F);
        assertEquals(1_000_000F, revenant.getHealth());
    }

    @Test
    void arrowsHealInsteadOfHurting() {
        SlayerBossMob revenant = boss(SlayerTier.IV, 217, 1_500_000);
        hit(revenant, DamageType.PLAYER_ATTACK, 500_000F);
        assertTrue(revenant.getAbility().absorbArrow(revenant, 100_000F));
        assertEquals(1_100_000F, revenant.getHealth());
        assertTrue(revenant.getAbility().absorbArrow(revenant, 9_000_000F));
        assertEquals(1_500_000F, revenant.getHealth());
    }

    @Test
    void enrageStartsAfterFortyFiveSecondsAndLastsTwelve() {
        assertFalse(RevenantHorrorAbility.isEnraged(0));
        assertFalse(RevenantHorrorAbility.isEnraged(44 * 20));
        assertTrue(RevenantHorrorAbility.isEnraged(45 * 20));
        assertTrue(RevenantHorrorAbility.isEnraged(57 * 20 - 1));
        assertFalse(RevenantHorrorAbility.isEnraged(57 * 20));
        assertTrue(RevenantHorrorAbility.isEnraged((57 + 45) * 20));
    }

    @Test
    void enrageRaisesTheDamageOfTheSpawnedBoss() {
        SlayerBossMob boss = spawn(boss(SlayerTier.III, 137, 400_000));
        double calm = boss.getStatistics().getOverall(ItemStatistic.DAMAGE);
        assertEquals(120D, calm);
        runTicks(boss, 46 * 20);
        assertTrue(boss.getStatistics().getOverall(ItemStatistic.DAMAGE) > calm);
        runTicks(boss, 12 * 20);
        assertEquals(calm, boss.getStatistics().getOverall(ItemStatistic.DAMAGE));
        boss.remove();
    }

    @Test
    void thermonuclearFreezesTheBossForFiveSeconds() {
        SlayerBossMob boss = spawn(boss(SlayerTier.V, 377, 10_000_000));
        runTicks(boss, 29 * 20);
        assertFalse(boss.isFrozen());
        runTicks(boss, 2 * 20);
        assertTrue(boss.isFrozen());
        runTicks(boss, 5 * 20);
        assertFalse(boss.isFrozen());
        boss.remove();
    }

    @Test
    void thermonuclearKillsMobsWithinSevenBlocks() {
        SlayerBossMob boss = spawn(boss(SlayerTier.V, 377, 10_000_000));
        SlayerMiniBossMob near = SlayerMiniBossMob.create(UUID.randomUUID(), SlayerMiniBossMob.Kind.ATONED_REVENANT);
        near.setInstance(boss.getInstance(), new Pos(13.5, 41, 8.5)).join();
        SlayerMiniBossMob far = SlayerMiniBossMob.create(UUID.randomUUID(), SlayerMiniBossMob.Kind.ATONED_REVENANT);
        far.setInstance(boss.getInstance(), new Pos(17.5, 41, 8.5)).join();

        runTicks(boss, 34 * 20);
        assertFalse(near.isDead());
        runTicks(boss, 2 * 20);
        assertTrue(near.isDead());
        assertFalse(far.isDead());
        boss.remove();
        far.remove();
    }

    @Test
    void redemptionRestoresAThousandthOfItsHealthPerSecond() {
        SlayerBossMob boss = spawn(boss(SlayerTier.V, 377, 10_000_000));
        hit(boss, DamageType.PLAYER_ATTACK, 1_000_000F);
        runTicks(boss, 5 * 20);
        assertEquals(9_050_000F, boss.getHealth());
        boss.remove();
    }

    @Test
    void tntHurtsLessTowardsTheEdgeAndFliesToItsCircle() {
        double center = AtonedHorrorAbility.tntDamageShare(0);
        double edge = AtonedHorrorAbility.tntDamageShare(AtonedHorrorAbility.TNT_RADIUS);
        assertTrue(center > edge && edge > 0 && center < 1);
        assertEquals(0, AtonedHorrorAbility.tntDamageShare(AtonedHorrorAbility.TNT_RADIUS + 0.01));

        Pos start = new Pos(0, 10, 0);
        Pos end = new Pos(8, 6, 4);
        assertEquals(end, AtonedHorrorAbility.flightPosition(start, end, 1));
        assertTrue(AtonedHorrorAbility.flightPosition(start, end, 0.5).y() > 8);
    }

    @Test
    void groundCirclesCoverTheFloorWithoutChangingIt() {
        InstanceContainer instance = floor();
        GroundCircle circle = new GroundCircle(instance, new Pos(8.5, 41, 8.5));
        circle.show(2, _ -> Block.BEDROCK);
        assertEquals(13, circle.shown().size());
        assertTrue(circle.shown().contains(new BlockVec(8, 40, 8)));
        assertEquals(Block.STONE, instance.getBlock(8, 40, 8));
        circle.clear();
        assertTrue(circle.shown().isEmpty());
    }

    private static void hit(SlayerBossMob boss, RegistryKey<DamageType> type, float amount) {
        boss.damage(new Damage(type, null, null, null, amount));
    }

    private static void runTicks(SlayerBossMob boss, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            boss.scheduler().processTick();
            boss.scheduler().processTickEnd();
        }
    }

    private static SlayerBossMob spawn(SlayerBossMob boss) {
        boss.setInstance(floor(), new Pos(8.5, 41, 8.5)).join();
        return boss;
    }

    private static InstanceContainer floor() {
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 41, Block.STONE));
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                instance.loadChunk(x, z).join();
            }
        }
        return instance;
    }

    private static SlayerBossMob boss(SlayerTier tier, int level, double health) {
        double damage = tier == SlayerTier.III ? 120 : 400;
        SlayerTierDefinition definition = new SlayerTierDefinition(tier, 0, 1, 1, level, health, damage, 120, 0,
                Optional.empty(), 180, 0);
        return SlayerBossMob.create(UUID.randomUUID(), "Tester",
                new SlayerBossProfile(SlayerType.REVENANT_HORROR, definition, List.of(MobType.UNDEAD), EntityType.ZOMBIE));
    }
}
