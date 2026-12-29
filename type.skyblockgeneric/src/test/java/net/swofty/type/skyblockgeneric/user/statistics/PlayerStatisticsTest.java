package net.swofty.type.skyblockgeneric.user.statistics;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.LivingEntity;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.island.MobCow;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.theend.MobEnderman_50;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerStatisticsTest {
    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        BestiaryRegistry.loadAll();
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        player.joined = 0;
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void regenerationFollowsTheHealthRegenStat() {
        assertEquals(2.5, PlayerStatistics.naturalRegeneration(100, 100, 0), 0.001);
        assertEquals(23, PlayerStatistics.naturalRegeneration(1000, 200, 0), 0.001);
        assertEquals(0, PlayerStatistics.naturalRegeneration(1000, -50, 0), 0.001);
    }


    @Test
    void bestiaryKillsGrantStrengthAgainstThatMob() {
        MobCow cow = new MobCow();
        assertEquals(0, player.getStatistics().getBestiaryStatistics(player, cow).getOverall(ItemStatistic.STRENGTH));

        player.getBestiaryData().getMobs().put(cow.getMobID(), 1_000_000);
        ItemStatistics bonus = player.getStatistics().getBestiaryStatistics(player, cow);

        assertEquals(15, bonus.getOverall(ItemStatistic.STRENGTH));
        assertEquals(15, bonus.getOverall(ItemStatistic.MAGIC_FIND));
    }

    @Test
    void killsOfAnyMobOfAFamilyCountForAllOfThem() {
        player.getBestiaryData().getMobs().put("ENDERMAN_42", 5);

        assertEquals(12, player.getStatistics().getBestiaryStatistics(player, new MobEnderman_50())
                .getOverall(ItemStatistic.STRENGTH));
    }

    @Test
    void trueDefenseReducesTrueDamage() {
        assertEquals(50, player.reduceTrueDamage(100), 0.001);
    }

    @Test
    void losingExactlyAllHealthKills() {
        player.setHealth(0);

        assertEquals(1, player.deaths);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private final PlayerStatistics statistics = new PlayerStatistics(this) {
            @Override
            public ItemStatistics allStatistics(SkyBlockPlayer causer, LivingEntity enemy) {
                return ItemStatistics.builder().withBase(ItemStatistic.TRUE_DEFENSE, 100D).build();
            }
        };
        private int deaths;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "CombatTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        @Override
        public PlayerStatistics getStatistics() {
            return statistics;
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }

        @Override
        public void kill() {
            deaths++;
        }
    }
}
