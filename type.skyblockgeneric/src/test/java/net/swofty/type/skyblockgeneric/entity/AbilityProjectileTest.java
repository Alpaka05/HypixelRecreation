package net.swofty.type.skyblockgeneric.entity;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.ai.GoalSelector;
import net.minestom.server.entity.ai.TargetSelector;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.loottable.OtherLoot;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AbilityProjectileTest {
    private static final int MAX_TICKS = 200;

    private Instance instance;
    private TestPlayer player;
    private final List<StubMob> mobs = new ArrayList<>();

    @BeforeEach
    void setUp() {
        MinecraftServer.init();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int chunkZ = -1; chunkZ <= 3; chunkZ++) {
            instance.loadChunk(0, chunkZ).join();
            instance.loadChunk(-1, chunkZ).join();
        }
        player = new TestPlayer(instance);
    }

    @AfterEach
    void cleanUp() {
        mobs.forEach(StubMob::despawnQuietly);
        player.remove();
    }

    @Test
    void stopsAtTheFirstMobUnlessItPierces() {
        spawnMob(6);
        spawnMob(10);

        List<SkyBlockMob> hit = new ArrayList<>();
        fly(projectile().onMobHit(mob -> {
            hit.add(mob);
            return false;
        }));
        assertEquals(List.of(mobs.get(0)), hit);

        hit.clear();
        fly(projectile().onMobHit(hit::add));
        assertEquals(mobs, hit);
    }

    @Test
    void endsInFrontOfABlockAndAtMaximumRange() {
        List<Pos> ends = new ArrayList<>();
        fly(projectile().maxDistance(12).onEnd(ends::add));
        assertEquals(0.5 + 12, ends.getFirst().z(), 0.01);

        for (int y = 0; y < 4; y++) instance.setBlock(0, y, 5, Block.STONE);
        fly(projectile().maxDistance(12).onEnd(ends::add));
        assertTrue(ends.getLast().z() < 5 && ends.getLast().z() > 4);
        assertEquals(2, ends.size());
    }

    @Test
    void crowdControlEndsOnItsOwn() throws InterruptedException {
        StubMob mob = spawnMob(3);
        mob.freeze(60);
        assertTrue(mob.isFrozen());
        mob.expose(1.1, 60);
        assertEquals(1.1, mob.getDamageTakenMultiplier());
        Thread.sleep(80);
        assertFalse(mob.isFrozen());
        assertEquals(1, mob.getDamageTakenMultiplier());

        double speed = mob.getAttributeValue(Attribute.MOVEMENT_SPEED);
        mob.slow(0.5, 5);
        mob.slow(0.5, 5);
        assertEquals(speed / 2, mob.getAttributeValue(Attribute.MOVEMENT_SPEED), 1e-6);
        for (int tick = 0; tick < 7; tick++) mob.tick(tick);
        assertEquals(speed, mob.getAttributeValue(Attribute.MOVEMENT_SPEED), 1e-6);
    }

    @Test
    void grapplingHookPullsTowardsTheBobberWithACap() {
        Vec near = GrapplingHook.pull(Pos.ZERO, new Pos(0, 0, 5), 1);
        assertTrue(near.z() > 0 && near.y() > 0);
        assertEquals(GrapplingHook.pull(Pos.ZERO, new Pos(0, 0, 25), 1), GrapplingHook.pull(Pos.ZERO, new Pos(0, 0, 30), 1));
    }

    private AbilityProjectile projectile() {
        return new AbilityProjectile(player, EntityType.SMALL_FIREBALL, 1.2);
    }

    private void fly(AbilityProjectile projectile) {
        projectile.setInstance(instance, new Pos(0.5, 1.5, 0.5)).join();
        for (int tick = 0; tick < MAX_TICKS && !projectile.isRemoved(); tick++) projectile.update(tick);
        assertTrue(projectile.isRemoved());
    }

    private StubMob spawnMob(double z) {
        StubMob mob = new StubMob();
        mob.setInstance(instance, new Pos(0.5, 0, z)).join();
        mobs.add(mob);
        return mob;
    }

    private static final class StubMob extends SkyBlockMob {
        private StubMob() {
            super(EntityType.ZOMBIE);
        }

        @Override public String getDisplayName() { return "Stub"; }
        @Override public Integer getLevel() { return 1; }
        @Override public List<GoalSelector> getGoalSelectors() { return List.of(); }
        @Override public List<TargetSelector> getTargetSelectors() { return List.of(); }
        @Override public ItemStatistics getBaseStatistics() {
            return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, 100D).withBase(ItemStatistic.SPEED, 100D).build();
        }
        @Override public SkyBlockLootTable getLootTable() { return null; }
        @Override public SkillCategories getSkillCategory() { return SkillCategories.COMBAT; }
        @Override public long damageCooldown() { return 500; }
        @Override public OtherLoot getOtherLoot() { return null; }
        @Override public List<MobType> getMobTypes() { return List.of(); }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance;

        private TestPlayer(Instance instance) {
            super(new GameProfile(UUID.randomUUID(), "AbilityTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            this.testInstance = instance;
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
