package net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.ability;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.registry.RegistryKey;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerBossProfile;
import net.swofty.type.skyblockgeneric.slayer.SlayerTier;
import net.swofty.type.skyblockgeneric.slayer.SlayerTierDefinition;
import net.swofty.type.skyblockgeneric.slayer.SlayerType;

/** A slayer boss on a flat stone floor, ticked by hand. */
final class BossFight {
    static final Pos START = new Pos(8, 40, 8);

    final InstanceContainer instance;
    final SlayerBossMob boss;
    private long time = System.currentTimeMillis();

    BossFight(SlayerType type, SlayerTier tier, double health, double damage) {
        instance = flatInstance();
        SlayerTierDefinition definition = new SlayerTierDefinition(tier, 0, 0, 0, 100, health, damage, 130, 0,
            Optional.empty(), 240, 0);
        boss = SlayerBossMob.create(UUID.randomUUID(), "Tester", new SlayerBossProfile(type, definition,
            List.of(type == SlayerType.SVEN_PACKMASTER ? MobType.ANIMAL : MobType.ARTHROPOD), type.entityType()));
        boss.setInstance(instance, START).join();
    }

    static InstanceContainer flatInstance() {
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.setGenerator(unit -> unit.modifier().fillHeight(0, 40, Block.STONE));
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                instance.loadChunk(x, z).join();
            }
        }
        return instance;
    }

    void ticks(int amount) {
        for (int i = 0; i < amount; i++) {
            boss.tick(time += 50);
        }
    }

    void hit(double amount) {
        hit(boss, amount, DamageType.PLAYER_ATTACK);
    }

    static void hit(SkyBlockMob mob, double amount, RegistryKey<DamageType> type) {
        mob.damage(new Damage(type, null, null, null, (float) amount));
    }

    void end() {
        boss.despawnBoss();
        MinecraftServer.getInstanceManager().unregisterInstance(instance);
    }
}
