package net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.registry.RegistryKey;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.MobArachne;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.MobArachnesBrood;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.spidersden.arachne.MobArachnesKeeper;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArachneFightTest {
    private Instance instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createWorld() {
        var container = MinecraftServer.getInstanceManager().createInstanceContainer();
        container.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        instance = container;
        instance.loadChunk(0, 0).join();
    }

    @AfterEach
    void removeWorld() {
        instance.getEntities().forEach(Entity::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void hidesBehindTenAndThenTwentySpiders() {
        MobArachne arachne = new MobArachne();
        arachne.setInstance(instance, new Pos(8, 40, 8)).join();
        assertEquals(20_000, arachne.getHealth(), 1);

        hit(arachne, 1_000_000, 10);
        assertEquals(10_000, arachne.getHealth(), 1);
        assertEquals(10, brood().size());
        assertFalse(arachne.damage(damage(DamageType.PLAYER_ATTACK, 500)));

        clearBrood(arachne);
        hit(arachne, 1_000, 6);
        assertEquals(4_000, arachne.getHealth(), 1);
        assertEquals(20, brood().size());

        clearBrood(arachne);
        hit(arachne, 1_000, 4);
        assertTrue(arachne.isDead());
    }

    @Test
    void onlyMeleeHurtsTheSpiders() {
        MobArachne arachne = new MobArachne();
        MobArachnesKeeper keeper = new MobArachnesKeeper();
        for (var type : List.of(DamageType.ARROW, DamageType.MAGIC)) {
            assertFalse(arachne.damage(damage(type, 100)));
            assertFalse(keeper.damage(damage(type, 100)));
        }
        assertTrue(new MobArachnesBrood().damage(damage(DamageType.ARROW, 100)));
        assertFalse(new MobArachnesBrood().damage(damage(DamageType.MAGIC, 100)));
    }

    @Test
    void takesItsBroodAlongWhenItLeaves() {
        MobArachne arachne = new MobArachne();
        arachne.setInstance(instance, new Pos(8, 40, 8)).join();
        hit(arachne, 1_000, 10);
        arachne.remove();
        assertTrue(brood().isEmpty());
    }

    private void clearBrood(MobArachne arachne) {
        brood().forEach(spider -> spider.damage(damage(DamageType.PLAYER_ATTACK, 4_000)));
        arachne.tick(0);
        assertFalse(arachne.isHiding());
    }

    private List<MobArachnesBrood> brood() {
        return instance.getEntities().stream().filter(MobArachnesBrood.class::isInstance).map(MobArachnesBrood.class::cast)
                .filter(spider -> !spider.isDead()).toList();
    }

    private static void hit(MobArachne arachne, float amount, int times) {
        for (int i = 0; i < times; i++) assertTrue(arachne.damage(damage(DamageType.PLAYER_ATTACK, amount)));
    }

    private static Damage damage(RegistryKey<DamageType> type, float amount) {
        return new Damage(type, null, null, null, amount);
    }
}
