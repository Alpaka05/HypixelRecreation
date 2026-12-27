package net.swofty.type.skyblockgeneric.entity.mob;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.EntityType;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SkyBlockMobHealthTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void mobsKeepHealthAboveTheVanillaAttributeCap() {
        SlayerMinionMob mob = SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
                "Primordial Minion", 186, EntityType.SILVERFISH, 1_500_000, 2_000, 100, List.of(MobType.ARTHROPOD)));

        assertEquals(1_500_000F, mob.getHealth());

        mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 500_000F));
        assertEquals(1_000_000F, mob.getHealth());
        assertFalse(mob.isDead());

        mob.damage(new Damage(DamageType.PLAYER_ATTACK, null, null, null, 1_000_000F));
        assertTrue(mob.isDead());
    }
}
