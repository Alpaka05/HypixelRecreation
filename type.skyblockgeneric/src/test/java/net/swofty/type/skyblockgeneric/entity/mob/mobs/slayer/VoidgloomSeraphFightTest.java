package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.slayer.enderman.BrokenHeartRadiation;
import net.swofty.type.skyblockgeneric.slayer.enderman.NukekubiFixation;
import net.swofty.type.skyblockgeneric.slayer.enderman.YangGlyph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VoidgloomSeraphFightTest {
    private static final double T4_HEALTH = 210_000_000;
    private InstanceContainer instance;
    private SlayerBossMob boss;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @BeforeEach
    void createWorld() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.END_STONE));
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                instance.loadChunk(x, z).join();
            }
        }
    }

    @AfterEach
    void removeWorld() {
        boss.despawnBoss();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void shieldTakesHitsWhateverTheirDamageAndComesBackAtTwoThirds() {
        spawn(SlayerTier.I, 300_000, 800);
        assertTrue(tag().endsWith("15 Hits"), tag());

        for (int i = 0; i < 14; i++) {
            assertTrue(hit(1_000_000));
        }
        assertTrue(tag().endsWith("1 Hit"), tag());
        assertEquals(1D, boss.getAbility().ferocityMultiplier());
        hit(0);
        assertEquals(300_000, boss.getHealth());
        assertFalse(boss.getAbility().absorbsHits());
        assertEquals(0.25D, boss.getAbility().ferocityMultiplier());

        hit(1_000_000);
        assertEquals(200_000, boss.getHealth(), 1);
        assertTrue(boss.getAbility().absorbsHits());

        breakShield(15);
        hit(1_000_000);
        breakShield(15);
        hit(1_000_000);
        assertTrue(boss.isDead());
    }

    @Test
    void tierFourIsImmuneWhileItsBeamsAreOutAndRaisesTheShieldAfterwards() {
        spawn(SlayerTier.IV, T4_HEALTH, 11_000);
        breakShield(100);

        hit((float) (T4_HEALTH / 5));
        assertNotNull(boss.getVehicle());
        assertEquals(EntityType.ARMOR_STAND, boss.getVehicle().getEntityType());
        assertTrue(boss.isFrozen());

        hit((float) T4_HEALTH);
        assertEquals(T4_HEALTH * 2 / 3, boss.getHealth(), 100);
        assertFalse(boss.getAbility().absorbsHits());

        assertTrue(tickUntil(60, () -> count(EntityType.GUARDIAN) == 12));
        assertFalse(hit(1_000));

        assertTrue(tickUntil(200, () -> boss.getVehicle() == null));
        assertEquals(0, count(EntityType.GUARDIAN));
        assertFalse(boss.isFrozen());
        assertTrue(boss.getAbility().absorbsHits());
        assertEquals(40, boss.getPosition().y(), 0.01);
    }

    @Test
    void glyphLandsAsABeaconAndLeavesNothingBehind() {
        spawn(SlayerTier.II, 12_000_000, 2_720);
        breakShield(30);
        hit(4_000_000);
        breakShield(30);
        hit(2_000_000);

        assertTrue(tickUntil(400, () -> beacon() != null));
        assertTrue(tickUntil(110, () -> beacon() == null));

        assertTrue(tickUntil(400, () -> beacon() != null));
        boss.despawnBoss();
        assertNull(beacon());
        assertEquals(0, count(EntityType.ARMOR_STAND));
    }

    @Test
    void headIsDestroyedByHalfASecondOfLookingAtIt() {
        spawn(SlayerTier.III, 50_000_000, 7_650);
        // The head must stay inside one chunk: teleporting into another one finishes asynchronously.
        Entity viewer = spectator(new Pos(8.5, 40, 8.5));
        NukekubiFixation head = new NukekubiFixation(instance, boss.getPosition(), viewer.getPosition());
        assertEquals(1, heads());

        viewer.setView(0, 90);
        for (int tick = 0; tick < 40; tick++) {
            assertFalse(head.tick(List.of(viewer)));
        }
        lookAtHead(viewer);
        for (int tick = 0; tick < 9; tick++) {
            assertFalse(head.tick(List.of(viewer)));
        }
        assertTrue(head.tick(List.of(viewer)));
        assertEquals(0, heads());
    }

    @Test
    void glyphShattersNextToAFighterAndExplodesOtherwise() {
        spawn(SlayerTier.II, 12_000_000, 2_720);
        assertEquals(YangGlyph.State.EXPLODED, runGlyph(List.of()));

        YangGlyph glyph = YangGlyph.launch(instance, boss.getPosition().add(0, 1.5, 0));
        assertNotNull(glyph);
        while (beacon() == null) {
            assertEquals(YangGlyph.State.ACTIVE, glyph.tick(List.of()));
        }
        Entity fighter = spectator(beacon().add(1.5, 0, 0.5));
        assertEquals(YangGlyph.State.SHATTERED, glyph.tick(List.of(fighter)));
        assertNull(beacon());
    }

    @Test
    void beamsHitWhoeverStandsStillAndPunishRunningAway() {
        spawn(SlayerTier.IV, T4_HEALTH, 11_000);
        Entity near = spectator(new Pos(5.5, 40, 5.5));
        Entity far = spectator(new Pos(25.5, 40, 0.5));
        List<Entity> beamHits = new ArrayList<>();
        List<Entity> outOfReach = new ArrayList<>();

        BrokenHeartRadiation radiation = new BrokenHeartRadiation(boss);
        int ticks = 0;
        while (!radiation.tick(List.of(near, far), beamHits::add, outOfReach::add)) {
            ticks++;
        }
        radiation.remove();

        assertEquals(160, ticks);
        assertEquals(List.of(near, near, near), beamHits);
        assertEquals(12, outOfReach.size());
        assertTrue(outOfReach.stream().allMatch(entity -> entity == far));
    }

    @Test
    void arrowsOfOtherBowsDoNoDamage() {
        spawn(SlayerTier.I, 300_000, 800);
        assertEquals(0D, boss.getAbility().arrowDamageMultiplier(null));
        assertEquals(800, boss.getStatistics().getOverall(ItemStatistic.DAMAGE));
    }

    private void spawn(SlayerTier tier, double health, double damage) {
        SlayerTierDefinition definition = new SlayerTierDefinition(
            tier, 0, 0, 0, 655, health, damage, 140, 0, Optional.empty(), 240, 0);
        boss = SlayerBossMob.create(UUID.randomUUID(), "Tester", new SlayerBossProfile(
            SlayerType.VOIDGLOOM_SERAPH, definition, List.of(MobType.ENDER), EntityType.ENDERMAN));
        boss.setInstance(instance, new Pos(0.5, 40, 0.5)).join();
    }

    private boolean hit(float amount) {
        return boss.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, amount));
    }

    private void breakShield(int hits) {
        assertTrue(boss.getAbility().absorbsHits());
        for (int i = 0; i < hits; i++) {
            hit(1);
        }
        assertFalse(boss.getAbility().absorbsHits());
    }

    private String tag() {
        return boss.buildNameTag().plain();
    }

    private boolean tickUntil(int maxTicks, BooleanSupplier condition) {
        long time = System.currentTimeMillis();
        for (int tick = 0; tick < maxTicks; tick++) {
            if (condition.getAsBoolean()) {
                return true;
            }
            boss.tick(time += 50);
        }
        return condition.getAsBoolean();
    }

    private long count(EntityType type) {
        return instance.getEntities().stream().filter(entity -> entity.getEntityType() == type).count();
    }

    private YangGlyph.State runGlyph(List<Entity> fighters) {
        YangGlyph glyph = YangGlyph.launch(instance, boss.getPosition().add(0, 1.5, 0));
        assertNotNull(glyph);
        YangGlyph.State state;
        do {
            state = glyph.tick(fighters);
        } while (state == YangGlyph.State.ACTIVE);
        assertNull(beacon());
        return state;
    }

    private Entity spectator(Pos position) {
        Entity entity = new LivingEntity(EntityType.ZOMBIE);
        entity.setInstance(instance, position).join();
        return entity;
    }

    private void lookAtHead(Entity viewer) {
        Entity head = instance.getEntities().stream().filter(VoidgloomSeraphFightTest::isHead).findFirst().orElseThrow();
        Pos eye = viewer.getPosition().add(0, viewer.getEyeHeight(), 0);
        Pos view = eye.withLookAt(head.getPosition().add(0, 1.7, 0));
        viewer.setView(view.yaw(), view.pitch());
    }

    private static boolean isHead(Entity entity) {
        return entity instanceof LivingEntity living && living.getHelmet().material() == Material.PLAYER_HEAD;
    }

    private long heads() {
        return instance.getEntities().stream()
            .filter(VoidgloomSeraphFightTest::isHead)
            .count();
    }

    private Pos beacon() {
        Pos center = boss.getPosition();
        for (int x = center.blockX() - 16; x <= center.blockX() + 16; x++) {
            for (int y = 34; y <= 43; y++) {
                for (int z = center.blockZ() - 16; z <= center.blockZ() + 16; z++) {
                    if (instance.isChunkLoaded(new Pos(x, y, z)) && instance.getBlock(x, y, z).compare(Block.BEACON)) {
                        return new Pos(x, y, z);
                    }
                }
            }
        }
        return null;
    }
}
