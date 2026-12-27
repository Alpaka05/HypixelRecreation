package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.minestom.server.registry.RegistryKey;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinibossFightTest {
    private static final int FLOOR = 80;
    private Instance instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createWorld() {
        var container = MinecraftServer.getInstanceManager().createInstanceContainer();
        container.setGenerator(unit -> unit.modifier().fillHeight(0, FLOOR, Block.STONE));
        instance = container;
    }

    @AfterEach
    void removeWorld() {
        instance.getEntities().forEach(Entity::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @ParameterizedTest
    @EnumSource(CrimsonMiniboss.class)
    void spawnsWithItsFullHealthAndFightsWithoutPlayers(CrimsonMiniboss kind) {
        CrimsonMinibossMob boss = spawn(kind);
        assertEquals(kind.getHealth(), boss.getHealth(), 1);
        assertTrue(kind.getArena().contains(boss.getHome()));
        assertTrue(boss.buildNameTag().plain().contains("[Lv" + kind.getLevel() + "]"));
        for (int tick = 0; tick < 400; tick++) boss.tick(tick * 50L);
        assertFalse(boss.isDead());
    }

    @Test
    void blocksOfAFightAreRestoredWhenTheBossLeaves() {
        BladesoulMob boss = (BladesoulMob) spawn(CrimsonMiniboss.BLADESOUL);
        Pos block = boss.getHome().withY(FLOOR - 1);
        assertTrue(boss.replaceBlock(block, Block.COAL_BLOCK));
        assertFalse(boss.replaceBlock(block, Block.GOLD_BLOCK));
        assertTrue(instance.getBlock(block).compare(Block.COAL_BLOCK));
        boss.remove();
        assertTrue(instance.getBlock(block).compare(Block.STONE));
    }

    @Test
    void onlyBlazingSoulsHurtAshfang() {
        AshfangMob ashfang = (AshfangMob) spawn(CrimsonMiniboss.ASHFANG);
        assertFalse(ashfang.damage(hit(DamageType.PLAYER_ATTACK, null, null, 5_000_000)));

        BlazingSoul soul = new BlazingSoul(ashfang);
        assertTrue(ashfang.damage(hit(DamageType.MAGIC, soul, null, BlazingSoul.DAMAGE)));
        assertEquals(48_000_000, ashfang.getHealth(), 8);
    }

    @Test
    void ashfangSummonsOnlyTakeTheirKindOfDamage() {
        AshfangMob ashfang = (AshfangMob) spawn(CrimsonMiniboss.ASHFANG);
        var acolyte = new AshfangMob.AshfangAcolyte(ashfang);
        var underling = new AshfangMob.AshfangUnderling(ashfang);
        var follower = new AshfangMob.AshfangFollower(ashfang);
        acolyte.setInstance(instance, ashfang.getHome()).join();
        underling.setInstance(instance, ashfang.getHome()).join();
        follower.setInstance(instance, ashfang.getHome()).join();

        assertTrue(acolyte.damage(hit(DamageType.PLAYER_ATTACK, null, null, 1_000)));
        assertFalse(acolyte.damage(hit(DamageType.ARROW, null, null, 1_000)));
        assertFalse(underling.damage(hit(DamageType.PLAYER_ATTACK, null, null, 1_000)));
        assertTrue(underling.damage(hit(DamageType.ARROW, null, null, 1_000)));
        assertFalse(follower.damage(hit(DamageType.ARROW, null, null, 1_000)));
    }

    @Test
    void killedSummonLeavesABlazingSoul() {
        AshfangMob ashfang = (AshfangMob) spawn(CrimsonMiniboss.ASHFANG);
        var acolyte = new AshfangMob.AshfangAcolyte(ashfang);
        acolyte.setInstance(instance, ashfang.getHome()).join();
        acolyte.damage(hit(DamageType.PLAYER_ATTACK, null, null, 2_000_000));
        assertTrue(acolyte.isDead());
        assertEquals(1, instance.getEntities().stream().filter(BlazingSoul.class::isInstance).count());
    }

    @Test
    void dukeIsOnlyVulnerableInsideTheFlameDomain() {
        CrimsonMinibossMob duke = spawn(CrimsonMiniboss.BARBARIAN_DUKE_X);
        assertTrue(duke.damage(hit(DamageType.PLAYER_ATTACK, null, null, 1_000_000)));
        duke.teleport(duke.getHome().add(12, 0, 0)).join();
        assertFalse(duke.damage(hit(DamageType.PLAYER_ATTACK, null, null, 1_000_000)));
        assertEquals(69_000_000, duke.getHealth(), 8);
    }

    @Test
    void magmaBossSoaksDamageInsteadOfDying() {
        MagmaBossMob boss = (MagmaBossMob) spawn(CrimsonMiniboss.MAGMA_BOSS);
        TestPlayer player = new TestPlayer(instance);
        try {
            assertTrue(boss.damage(hit(DamageType.PLAYER_ATTACK, player, player, 20_000_000)));
            assertEquals(140_000_000, boss.getHealth(), 16);
            boss.damage(hit(DamageType.PLAYER_ATTACK, player, player, 500_000_000));
            assertEquals(128_000_000, boss.getHealth(), 16);
            assertFalse(boss.isDead());
            assertEquals(96_000_000, boss.getDamageTally().of(player.getUuid()), 1);
            assertFalse(boss.damage(hit(DamageType.PLAYER_ATTACK, player, player, 1_000_000)));
        } finally {
            player.remove();
        }
    }

    private CrimsonMinibossMob spawn(CrimsonMiniboss kind) {
        CrimsonMinibossMob boss = kind.getFactory().get();
        instance.loadChunk(kind.spawnColumn()).join();
        boss.setInstance(instance, kind.spawnPosition(instance)).join();
        return boss;
    }

    private static Damage hit(RegistryKey<DamageType> type, Entity source, Entity attacker, float amount) {
        return new Damage(type, source, attacker, null, amount);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance;

        private TestPlayer(Instance instance) {
            super(new GameProfile(UUID.randomUUID(), "BossTest"), new PlayerConnection() {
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
