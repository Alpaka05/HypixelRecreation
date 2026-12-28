package net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BayouSeaCreaturesTest {
    private InstanceContainer instance;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createInstance() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
    }

    @AfterEach
    void cleanup() {
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }

    @Test
    void everyCreatureSpawnsWithItsHealthAndLoot() {
        for (SeaCreatureProfile profile : BayouSeaCreatures.ALL) {
            SeaCreatureMob mob = spawn(profile);
            assertEquals(profile.health(), mob.getHealth(), profile.id());
            assertFalse(profile.lootTable().roll(null, mob).isEmpty(), profile.id());
        }
    }

    @Test
    void bayouSludgeSplitsIntoSludglings() {
        spawn(BayouSeaCreatures.BAYOU_SLUDGE).kill();

        List<SeaCreatureProfile> remaining = SkyBlockMob.getMobs().stream()
                .map(mob -> ((SeaCreatureMob) mob).getProfile()).toList();
        assertTrue(remaining.size() == 2 || remaining.size() == 3, () -> "left " + remaining.size());
        assertTrue(remaining.stream().allMatch(profile -> profile == BayouSeaCreatures.BAYOU_SLUDGLING));
    }

    @Test
    void titanoboaLosesOneHealthPerHit() {
        SeaCreatureMob titanoboa = spawn(BayouSeaCreatures.TITANOBOA);
        titanoboa.damage(new Damage(DamageType.GENERIC, null, null, null, 1_000_000));
        assertEquals(19, titanoboa.getHealth());
    }

    private SeaCreatureMob spawn(SeaCreatureProfile profile) {
        SeaCreatureMob mob = SeaCreatureMob.create(profile);
        mob.setInstance(instance, new Pos(8, 42, 8)).join();
        return mob;
    }
}
