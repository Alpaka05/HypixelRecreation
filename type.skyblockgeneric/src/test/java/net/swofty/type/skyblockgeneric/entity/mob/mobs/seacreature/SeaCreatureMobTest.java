package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeaCreatureMobTest {
    private static final Pos POND = new Pos(8, 42, 8);
    private InstanceContainer instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createInstance() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        instance.loadChunk(0, 0).join();
    }

    @AfterEach
    void cleanup() {
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
    }

    @Test
    void everyWaterCreatureCanBeSpawned() {
        for (SeaCreatureProfile profile : WaterSeaCreatures.ALL) {
            SeaCreatureMob mob = spawn(profile, null);
            assertEquals(profile.displayName(), mob.getDisplayName());
            assertEquals(profile.id(), mob.getMobID());
        }
    }

    @Test
    void shieldedCreaturesLoseOneHealthPerHit() {
        SeaCreatureMob guardian = spawn(SeaCreatureSpawner.getProfile("HUB_GUARDIAN"), null);

        hit(guardian, 5000F);

        assertEquals(14F, guardian.getHealth());
        assertEquals(1D, guardian.modifyIncomingDamage(UUID.randomUUID(), true, 5000D));
    }

    @Test
    void waterHydraSplitsOnceAtHalfHealth() {
        UUID owner = UUID.randomUUID();
        SeaCreatureMob hydra = spawn(SeaCreatureSpawner.getProfile("WATER_HYDRA"), owner);

        for (int i = 0; i < 4; i++) hit(hydra, 1F);
        assertEquals(1, SkyBlockMob.getMobs().size());
        for (int i = 0; i < 3; i++) hit(hydra, 1F);

        List<SkyBlockMob> mobs = SkyBlockMob.getMobs();
        assertEquals(2, mobs.size());
        SeaCreatureMob half = (SeaCreatureMob) mobs.stream().filter(mob -> mob != hydra).findFirst().orElseThrow();
        assertEquals(5F, half.getHealth());
        assertFalse(half.isCountingTowardsCap());
    }

    @Test
    void lastTadpoleOfTheGangTurnsIntoTheFrog() {
        SeaCreatureProfile liltad = WaterSeaCreatures.liltad(new AtomicInteger(3));
        List<SeaCreatureMob> gang = List.of(spawn(liltad, null), spawn(liltad, null), spawn(liltad, null));

        gang.get(0).kill();
        gang.get(1).kill();
        assertEquals(0, frogs());
        gang.get(2).kill();
        assertEquals(1, frogs());
    }

    private static long frogs() {
        return SkyBlockMob.getMobs().stream()
                .filter(mob -> ((SeaCreatureMob) mob).getSeaCreatureId().equals("TADGANG")).count();
    }

    @Test
    void werewolfDamageGrowsUpToThreeTimes() {
        assertEquals(1D, SeaCreatureAbilities.werewolfMultiplier(0));
        assertEquals(1.2D, SeaCreatureAbilities.werewolfMultiplier(20), 1e-9);
        assertEquals(3D, SeaCreatureAbilities.werewolfMultiplier(200), 1e-9);
        assertEquals(3D, SeaCreatureAbilities.werewolfMultiplier(5000), 1e-9);
        assertEquals(250D, spawn(SeaCreatureSpawner.getProfile("WEREWOLF"), null)
                .getStatistics().getOverall(ItemStatistic.DAMAGE), 1e-9);
    }

    @Test
    void rodsHitTwiceAsHardAndLegendaryCatchesAreProtected() {
        UUID owner = UUID.randomUUID();
        SeaCreatureMob yeti = spawn(SeaCreatureSpawner.getProfile("YETI"), owner);

        assertEquals(200D, yeti.modifyIncomingDamage(owner, true, 100D));
        assertEquals(100D, yeti.modifyIncomingDamage(owner, false, 100D));
        assertEquals(1D, yeti.modifyIncomingDamage(UUID.randomUUID(), false, 100D));
    }

    @Test
    void capsCountPerPlayerAndPerServer() {
        assertTrue(SeaCreatureSpawner.hasRoom(9, 59, 60));
        assertFalse(SeaCreatureSpawner.hasRoom(10, 10, 60));
        assertFalse(SeaCreatureSpawner.hasRoom(0, 60, 60));
        assertFalse(SeaCreatureSpawner.hasRoom(0, 30, 30));
    }

    @Test
    void creatureLeavesWithItsOwner() {
        SeaCreatureMob mob = spawn(SeaCreatureSpawner.getProfile("SQUID"), UUID.randomUUID());

        for (int tick = 0; tick < 20; tick++) mob.tick(System.currentTimeMillis());

        assertTrue(mob.isRemoved());
    }

    private SeaCreatureMob spawn(SeaCreatureProfile profile, UUID owner) {
        SeaCreatureMob mob = SeaCreatureMob.create(profile, owner, true);
        mob.setInstance(instance, POND).join();
        return mob;
    }

    private static void hit(SeaCreatureMob mob, float amount) {
        mob.damage(new Damage(DamageType.GENERIC, null, null, null, amount));
    }
}
