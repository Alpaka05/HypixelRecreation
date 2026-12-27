package net.swofty.type.skyblockgeneric.entity.mob.ai;

import lombok.SneakyThrows;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.EntityType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.ServerType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobDiveGhast;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobGhast;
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
class FlyingMobGoalsTest {
    private static final Pos GROUND = new Pos(520, 40, 520);
    private Map<String, SkyBlockRegion> cache;
    private Map<String, SkyBlockRegion> originalRegions;
    private InstanceContainer instance;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void initialize() throws ReflectiveOperationException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        Field cacheField = SkyBlockRegion.class.getDeclaredField("REGION_CACHE");
        cacheField.setAccessible(true);
        cache = (Map<String, SkyBlockRegion>) cacheField.get(null);
        originalRegions = new HashMap<>(cache);
        cache.clear();
        cache.put("wasteland", new SkyBlockRegion("wasteland", new Pos(480, 30, 480), new Pos(560, 90, 560),
                RegionType.THE_WASTELAND, ServerType.SKYBLOCK_CRIMSON_ISLE));
        refresh();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        for (int x = 29; x <= 35; x++) {
            for (int z = 29; z <= 35; z++) instance.loadChunk(x, z).join();
        }
    }

    @AfterEach
    void restore() {
        instance.getEntities().forEach(Entity::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
        cache.clear();
        cache.putAll(originalRegions);
        refresh();
    }

    @Test
    void aGhastAppearsInTheSkyAndDriftsInsideItsRegion() {
        MobGhast ghast = new MobGhast();
        ghast.setInstance(instance, GROUND).join();
        Pos start = ghast.getPosition();
        assertTrue(start.y() >= 60, "height " + start.y());

        FlyingStrollGoal goal = new FlyingStrollGoal(ghast, 16, 0.5, RegionType.THE_WASTELAND);
        assertTrue(goal.shouldStart());
        goal.start();
        for (int tick = 0; tick < 200 && !goal.shouldEnd(); tick++) goal.tick(0);

        assertTrue(ghast.getPosition().distance(start) > 0.4);
        assertEquals(RegionType.THE_WASTELAND, SkyBlockRegion.getRegionOfEntity(ghast).getType());
    }

    @Test
    void aDiveGhastIgnitesThenDivesAndIsGoneAfterwards() {
        MobDiveGhast ghast = new MobDiveGhast();
        ghast.setInstance(instance, GROUND).join();
        Entity target = new Entity(EntityType.ARMOR_STAND);
        target.setInstance(instance, GROUND.add(5, 0, 0)).join();
        DiveAttackGoal goal = new DiveAttackGoal(ghast) {
            @Override
            public Entity findTarget() {
                return target;
            }
        };
        Pos start = ghast.getPosition();

        assertTrue(goal.shouldStart());
        goal.start();
        for (int tick = 0; tick < 40; tick++) goal.tick(0);
        assertEquals(start.asVec(), ghast.getPosition().asVec());

        for (int tick = 0; tick < 60 && !ghast.isRemoved(); tick++) goal.tick(0);
        assertTrue(ghast.isRemoved());
        assertTrue(ghast.getPosition().distance(target.getPosition()) < 3);
    }

    @SneakyThrows
    private static void refresh() {
        Method update = SkyBlockRegion.class.getDeclaredMethod("updateRegionSnapshot");
        update.setAccessible(true);
        update.invoke(null);
    }
}
