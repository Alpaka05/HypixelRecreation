package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingRegistry;
import net.swofty.type.skyblockgeneric.fishing.registry.FishingTableDefinition;
import net.swofty.type.skyblockgeneric.fishing.registry.SeaCreatureDefinition;
import net.swofty.type.skyblockgeneric.loottable.SkyBlockLootTable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LavaSeaCreatureTest {
    @TempDir
    static Path empty;
    private InstanceContainer instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        FishingRegistry.loadAll(Path.of("..", "configuration", "skyblock", "fishing").toFile());
    }

    @AfterAll
    static void clearConfiguration() {
        FishingRegistry.loadAll(empty.toFile());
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
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void everyCreatureInTheLavaTableCanSpawnAndGivesItsConfiguredXp() {
        FishingTableDefinition table = FishingRegistry.getTable("CRIMSON_ISLE_LAVA");
        assertEquals(LavaSeaCreatureProfiles.ALL.size(), table.seaCreatures().size());
        for (FishingTableDefinition.SeaCreatureRoll roll : table.seaCreatures()) {
            SeaCreatureDefinition definition = FishingRegistry.getSeaCreature(roll.seaCreatureId());
            SeaCreatureProfile profile = SeaCreatureSpawner.getProfile(roll.seaCreatureId());
            assertNotNull(definition, roll.seaCreatureId());
            assertNotNull(profile, roll.seaCreatureId());
            assertEquals(definition.skillXp(), profile.fishingXpReward(), roll.seaCreatureId());
        }
    }

    @Test
    void magmaSlugSplitsAndOnlyTheLastBabyDropsLoot() {
        SeaCreatureMob slug = spawn(LavaSeaCreatureProfiles.MAGMA_SLUG);
        slug.kill();
        assertNull(slug.getLootTable());

        List<SeaCreatureMob> babies = creatures("BABY_MAGMA_SLUG");
        assertEquals(3, babies.size());
        babies.get(0).kill();
        babies.get(1).kill();
        assertNull(babies.get(0).getLootTable());
        assertNull(babies.get(1).getLootTable());

        babies.get(2).kill();
        SkyBlockLootTable loot = babies.get(2).getLootTable();
        assertNotNull(loot);
        assertTrue(loot.getLootTableItems().contains(ItemType.LUMP_OF_MAGMA));
    }

    @Test
    void lordJawbusIsInvulnerableUntilHisFollowersDie() {
        SeaCreatureMob jawbus = spawn(LavaSeaCreatureProfiles.LORD_JAWBUS);
        hit(jawbus, 45_000_000);
        jawbus.tick(0);
        List<SkyBlockMob> followers = SkyBlockMob.getMobs().stream()
                .filter(mob -> mob != jawbus && mob.getInstance() == instance).toList();
        assertEquals(2, followers.size());

        float health = jawbus.getHealth();
        hit(jawbus, 1_000_000);
        assertEquals(health, jawbus.getHealth());

        followers.forEach(SkyBlockMob::remove);
        jawbus.tick(0);
        hit(jawbus, 1_000_000);
        assertEquals(health - 1_000_000, jawbus.getHealth());
    }

    @Test
    void creaturesSwimToTheSurfaceOfALavaPool() {
        for (int x = 4; x < 13; x++) {
            for (int z = 4; z < 13; z++) {
                for (int y = 30; y < 40; y++) instance.setBlock(x, y, z, Block.LAVA);
            }
        }
        SeaCreatureMob mob = SeaCreatureMob.create(LavaSeaCreatureProfiles.MOOGMA);
        mob.setInstance(instance, new Pos(8, 31, 8)).join();
        double highest = 0;
        for (int tick = 0; tick < 100; tick++) {
            mob.tick(tick * 50L);
            highest = Math.max(highest, mob.getPosition().y());
        }
        assertTrue(highest >= 39, "highest y was " + highest);
        assertTrue(mob.getPosition().y() >= 38, "ended at " + mob.getPosition().y());
    }

    private SeaCreatureMob spawn(SeaCreatureProfile profile) {
        SeaCreatureMob mob = SeaCreatureMob.create(profile);
        mob.setInstance(instance, new Pos(8, 41, 8)).join();
        return mob;
    }

    private List<SeaCreatureMob> creatures(String id) {
        return SkyBlockMob.getMobs().stream().filter(SeaCreatureMob.class::isInstance).map(SeaCreatureMob.class::cast)
                .filter(mob -> mob.getSeaCreatureId().equals(id)).toList();
    }

    private static void hit(SeaCreatureMob mob, float amount) {
        mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, amount));
    }
}
