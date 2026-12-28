package net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.miniboss;

import net.minestom.server.MinecraftServer;
import net.minestom.server.ServerFlag;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.Entity;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.Block;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.entity.hologram.HologramEntity;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Plays the fights tick by tick against a player who never dies. */
class MinibossSimulationTest {
    private Instance instance;
    private Fighter fighter;
    private long time;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createWorld() {
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
    }

    @AfterEach
    void removeWorld() {
        if (fighter != null) fighter.remove();
        List.copyOf(instance.getEntities()).forEach(Entity::remove);
    }

    @ParameterizedTest
    @EnumSource(CrimsonMiniboss.class)
    void attacksThePlayerAndCleansUpAfterwards(CrimsonMiniboss kind) {
        CrimsonMinibossMob boss = start(kind);
        for (int tick = 0; tick < 2_600; tick++) {
            if (tick % 10 == 0) boss.damage(new Damage(DamageType.PLAYER_ATTACK, null, fighter, null, 1_000));
            tick(boss);
        }
        assertTrue(fighter.damageTaken > 0, kind + " never hurt the player");

        boss.remove();
        for (int tick = 0; tick < 300; tick++) tickEntities();
        assertEquals(0, instance.getEntities().stream()
                .filter(entity -> entity != fighter && entity.getClass().getPackageName().equals(boss.getClass().getPackageName())).count());
        for (int x = kind.getArena().minX(); x <= kind.getArena().maxX(); x++) {
            for (int z = kind.getArena().minZ(); z <= kind.getArena().maxZ(); z++) {
                if (!instance.isChunkLoaded(new Pos(x, 0, z))) continue;
                assertTrue(instance.getBlock(x, floor(kind) - 1, z).compare(Block.STONE), kind + " left a block");
            }
        }
    }

    @Test
    void magmaBossSplitsFiveTimesFleesAndDies() {
        MagmaBossMob boss = (MagmaBossMob) start(CrimsonMiniboss.MAGMA_BOSS);
        int tick = 0;
        while (!boss.isDead() && tick++ < 12_000) {
            if (tick % 20 == 0) {
                boss.damage(new Damage(DamageType.PLAYER_ATTACK, null, fighter, null, 1_000_000));
                instance.getEntities().stream().filter(MagmaBossMob.SplitMagma.class::isInstance)
                        .map(MagmaBossMob.SplitMagma.class::cast).filter(magma -> !magma.isDead()).limit(3)
                        .forEach(magma -> magma.damage(
                                new Damage(DamageType.PLAYER_ATTACK, null, null, null, 2_000_000)));
            }
            tick(boss);
        }
        assertTrue(boss.isDead(), "still alive after " + tick + " ticks: " + boss.state() + ", "
                + boss.getHealth() + " health at " + boss.getPosition());
        // Five cycles of at least 32M and the 10M of the fleeing form.
        assertTrue(boss.getDamageTally().of(fighter.getUuid()) >= 170_000_000);
    }

    @Test
    void ashfangDiesToTwentyFiveBlazingSouls() {
        AshfangMob boss = (AshfangMob) start(CrimsonMiniboss.ASHFANG);
        for (int soul = 0; soul < 25; soul++) {
            BlazingSoul blazingSoul = new BlazingSoul(boss);
            blazingSoul.setInstance(instance, boss.getHome().add(-6, 0, 0)).join();
            fighter.teleport(boss.getHome().add(-8, 0, 0).withView(-90, 0)).join();
            blazingSoul.launch(fighter);
            for (int tick = 0; tick < 10; tick++) blazingSoul.tick(time += 50);
        }
        assertTrue(boss.isDead());
        assertEquals(50_000_000, boss.getDamageTally().of(fighter.getUuid()), 100);
    }

    private static int floor(CrimsonMiniboss kind) {
        return kind.getSpawn() == null ? kind.getArena().minY() + 5 : (int) kind.getSpawn().y();
    }

    private CrimsonMinibossMob start(CrimsonMiniboss kind) {
        int floor = floor(kind);
        instance
                .setGenerator(unit -> unit.modifier().fillHeight(0, floor, Block.STONE));
        CrimsonMiniboss.Arena arena = kind.getArena();
        // A player can only enter an instance synchronously once every chunk in view is there.
        int view = ServerFlag.CHUNK_VIEW_DISTANCE + 1;
        List<CompletableFuture<?>> chunks = new ArrayList<>();
        for (int x = (arena.minX() >> 4) - view; x <= (arena.maxX() >> 4) + view; x++) {
            for (int z = (arena.minZ() >> 4) - view; z <= (arena.maxZ() >> 4) + view; z++) {
                chunks.add(instance.loadChunk(x, z));
            }
        }
        CompletableFuture.allOf(chunks.toArray(CompletableFuture[]::new)).join();
        CrimsonMinibossMob boss = kind.getFactory().get();
        boss.setInstance(instance, kind.spawnPosition(instance)).join();
        fighter = new Fighter();
        fighter.setInstance(instance, boss.getHome().add(3, 0, 0)).join();
        assertTrue(instance.getPlayers().contains(fighter));
        return boss;
    }

    private void tick(CrimsonMinibossMob boss) {
        // Stays near the boss, but steps away from it now and then.
        if (time % 5_000 == 0) {
            Pos spot = boss.kind().getArena().clamp(boss.getHome().add(time % 10_000 == 0 ? 3 : 9, 0, 2), 1);
            fighter.teleport(spot).join();
        }
        tickEntities();
    }

    private void tickEntities() {
        time += 50;
        for (Entity entity : List.copyOf(instance.getEntities())) {
            if (entity instanceof HologramEntity) {
                entity.remove();
            } else if (entity != fighter && !entity.isRemoved()) {
                entity.tick(time);
            }
        }
    }

    private static final class Fighter extends SkyBlockPlayer {
        private double damageTaken;
        private PlayerStatistics statistics;

        private Fighter() {
            super(new GameProfile(UUID.randomUUID(), "Fighter"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
            setGameMode(GameMode.SURVIVAL);
        }

        @Override
        public PlayerStatistics getStatistics() {
            if (statistics == null) {
                statistics = new PlayerStatistics(this) {
                    @Override
                    public ItemStatistics allStatistics() {
                        return ItemStatistics.builder().withBase(ItemStatistic.HEALTH, 10_000D)
                                .withBase(ItemStatistic.DEFENSE, 100D).build();
                    }
                };
            }
            return statistics;
        }

        @Override
        public boolean damage(Damage damage) {
            damageTaken += damage.getAmount();
            return true;
        }

        @Override
        public float getMaxHealth() {
            return 10_000;
        }

        @Override
        public boolean isDead() {
            return false;
        }
    }
}
