package net.swofty.type.skyblockgeneric.entity.mob.ai;

import lombok.SneakyThrows;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityCreature;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.ServerType;
import net.swofty.type.skyblockgeneric.entity.mob.impl.RegionPopulator;
import net.swofty.type.skyblockgeneric.region.RegionType;
import net.swofty.type.skyblockgeneric.region.SkyBlockRegion;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(30)
class RegionSpawnAndStrollTest {
    private Map<String, SkyBlockRegion> cache;
    private Map<String, SkyBlockRegion> originalRegions;
    private InstanceContainer instance;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void initialize() throws ReflectiveOperationException {
        MinecraftServer.init();
        Field cacheField = SkyBlockRegion.class.getDeclaredField("REGION_CACHE");
        cacheField.setAccessible(true);
        cache = (Map<String, SkyBlockRegion>) cacheField.get(null);
        originalRegions = new HashMap<>(cache);
        cache.clear();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        for (int x = 30; x <= 33; x++) {
            for (int z = 30; z <= 33; z++) instance.loadChunk(x, z).join();
        }
        region("outer", RegionType.MYSTIC_MARSH, new Pos(480, 30, 480), new Pos(540, 60, 540));
        region("inner", RegionType.SCARLETON, new Pos(480, 30, 480), new Pos(510, 60, 540));
        refresh();
    }

    @AfterEach
    void restore() {
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        cache.clear();
        cache.putAll(originalRegions);
        refresh();
    }

    @Test
    void neverSpawnsInsideASmallerRegionOfAnotherType() {
        int found = 0;
        for (int i = 0; i < 200; i++) {
            Pos position = RegionPopulator.findSpawnPosition(RegionType.MYSTIC_MARSH, instance);
            if (position == null) continue;
            found++;
            assertEquals(RegionType.MYSTIC_MARSH, SkyBlockRegion.getRegionOfPosition(position).getType());
            assertEquals(40, position.blockY());
        }
        assertTrue(found > 100, "found " + found);
    }

    @Test
    void strollsAroundWhereTheMobStandsAndStaysInItsRegion() {
        EntityCreature mob = new EntityCreature(EntityType.ZOMBIE);
        RandomRegionStrollGoal goal = new RandomRegionStrollGoal(mob, 12, RegionType.MYSTIC_MARSH);
        mob.setInstance(instance, new Pos(515, 40, 515)).join();

        int found = 0;
        for (int i = 0; i < 100; i++) {
            Pos target = goal.pickTarget(instance);
            if (target == null) continue;
            found++;
            assertTrue(target.distance(mob.getPosition()) <= 17);
            assertEquals(RegionType.MYSTIC_MARSH, SkyBlockRegion.getRegionOfPosition(target).getType());
        }
        assertTrue(found > 50, "found " + found);
        mob.remove();
    }

    private void region(String name, RegionType type, Pos first, Pos second) {
        cache.put(name, new SkyBlockRegion(name, first, second, type, ServerType.SKYBLOCK_CRIMSON_ISLE));
    }

    @SneakyThrows
    private static void refresh() {
        Method update = SkyBlockRegion.class.getDeclaredMethod("updateRegionSnapshot");
        update.setAccessible(true);
        update.invoke(null);
    }
}
