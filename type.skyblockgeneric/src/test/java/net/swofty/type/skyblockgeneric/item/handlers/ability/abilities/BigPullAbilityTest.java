package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.AbilityProjectile;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobElleBlaze;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobFlare;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobSmolderingBlaze;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobWitherSkeleton;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(30)
class BigPullAbilityTest {
    private final List<SkyBlockMob> mobs = new ArrayList<>();
    private Instance instance;
    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void setUp() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int chunkZ = -1; chunkZ <= 2; chunkZ++) {
            instance.loadChunk(0, chunkZ).join();
            instance.loadChunk(-1, chunkZ).join();
        }
        player = new TestPlayer(instance);
    }

    @AfterEach
    void cleanUp() {
        mobs.forEach(SkyBlockMob::despawnQuietly);
        player.remove();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void pullsAHoveringBlazeDownAndDoublesItsDamageTaken() {
        SkyBlockMob blaze = spawn(new MobElleBlaze(), 8);
        assertTrue(blaze.hasNoGravity());

        throwHook();

        assertTrue(blaze.getVelocity().z() < 0);
        assertFalse(blaze.hasNoGravity());
        assertEquals(2, blaze.getDamageTakenMultiplier());
        blaze.expose(1.1, 10_000);
        assertEquals(2.2, blaze.getDamageTakenMultiplier(), 1e-9);
        assertTrue(BigPullAbility.pull(player, blaze));
        assertEquals(2.2, blaze.getDamageTakenMultiplier(), 1e-9);
    }

    @Test
    void fliesPastOtherMobsAndHooksOnlyTheFirstBlaze() {
        SkyBlockMob skeleton = spawn(new MobWitherSkeleton(), 4);
        SkyBlockMob near = spawn(new MobSmolderingBlaze(), 8);
        SkyBlockMob far = spawn(new MobSmolderingBlaze(), 12);

        throwHook();

        assertEquals(1, skeleton.getDamageTakenMultiplier());
        assertEquals(2, near.getDamageTakenMultiplier());
        assertEquals(1, far.getDamageTakenMultiplier());
    }

    @Test
    void doesNotReachBeyondFifteenBlocks() {
        SkyBlockMob blaze = spawn(new MobSmolderingBlaze(), 18);
        throwHook();
        assertEquals(1, blaze.getDamageTakenMultiplier());
    }

    @Test
    void leavesTheStationaryFlareAlone() {
        SkyBlockMob flare = spawn(new MobFlare(), 5);
        assertFalse(BigPullAbility.pull(player, flare));
        assertEquals(1, flare.getDamageTakenMultiplier());
    }

    @Test
    void theInfernoDemonlordIsImmune() {
        SlayerBossMob boss = SlayerBossMob.create(UUID.randomUUID(), "Tester", new SlayerBossProfile(
                SlayerType.INFERNO_DEMONLORD,
                new SlayerTierDefinition(SlayerTier.I, 0, 0, 0, 100, 2_500_000, 1_000, 130, 0, Optional.empty(), 240, 0),
                List.of(MobType.INFERNAL), SlayerType.INFERNO_DEMONLORD.entityType()));
        mobs.add(boss);
        assertFalse(BigPullAbility.pull(player, boss));
        assertEquals(1, boss.getDamageTakenMultiplier());
    }

    @Test
    @SuppressWarnings("unchecked")
    void moodyGrappleshotCastsItWithARightClick() throws IOException {
        Map<String, Object> config = ((List<Map<String, Object>>) YamlFileUtils
                .loadYaml(new File("../configuration/skyblock/items/crimson.yml")).get("items")).stream()
                .filter(item -> "MOODY_GRAPPLESHOT".equals(item.get("id"))).findFirst().orElseThrow();
        ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(config);

        RegisteredAbility ability = item.getComponent(AbilityComponent.class)
                .getAbility(RegisteredAbility.AbilityActivation.RIGHT_CLICK);
        assertInstanceOf(BigPullAbility.class, ability);
        assertEquals(AbilityRegistry.getAbility("BIG_PULL"), ability);
        assertEquals(20, ability.getCooldownTicks());
        assertEquals("<8>Mana Cost: <3>30", ability.getCost().getLoreDisplay());
    }

    private void throwHook() {
        assertTrue(new BigPullAbility().getAction().execute(player, null, null, null));
        Entity hook = instance.getEntities().stream().filter(AbilityProjectile.class::isInstance).findFirst().orElseThrow();
        for (int tick = 0; tick < 40 && !hook.isRemoved(); tick++) hook.update(tick);
        assertTrue(hook.isRemoved());
    }

    private SkyBlockMob spawn(SkyBlockMob mob, double z) {
        mob.setInstance(instance, new Pos(0.5, 41, z)).join();
        mobs.add(mob);
        return mob;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance;

        private TestPlayer(Instance instance) {
            super(new GameProfile(UUID.randomUUID(), "GrappleTest"), new PlayerConnection() {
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

        @Override
        public Pos getPosition() {
            return new Pos(0.5, 40, 0.5);
        }
    }
}
