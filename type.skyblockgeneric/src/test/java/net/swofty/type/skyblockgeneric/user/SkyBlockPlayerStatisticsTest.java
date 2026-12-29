package net.swofty.type.skyblockgeneric.user;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.instance.Instance;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SkyBlockPlayerStatisticsTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void maxHealthUsesTheProvidedRegularStatistics() {
        TestPlayer player = new TestPlayer();
        try {
            ItemStatistics statistics = ItemStatistics.builder()
                    .withBase(ItemStatistic.HEALTH, 275D)
                    .withBase(ItemStatistic.DEFENSE, 140D)
                    .withBase(ItemStatistic.INTELLIGENCE, 80D)
                    .withBase(ItemStatistic.SPEED, 125D)
                    .build();

            assertEquals(275F, player.getMaxHealth(statistics));
            assertEquals(140D, statistics.getOverall(ItemStatistic.DEFENSE));
            assertEquals(80D, statistics.getOverall(ItemStatistic.INTELLIGENCE));
            assertEquals(125D, statistics.getOverall(ItemStatistic.SPEED));
        } finally {
            player.remove();
        }
    }

    @Test
    void goldenHeartsAreShownOnTheScaleOfTheHealth() {
        TestPlayer player = new TestPlayer();
        try {
            player.maxHealth = 1215;
            player.setAdditionalHearts(365);
            assertEquals(365F, player.getAdditionalHearts());
            assertEquals(6F, player.getPlayerMeta().getAdditionalHearts(), 0.01F);

            player.refreshAbsorptionHearts(730);
            assertEquals(365F, player.getAdditionalHearts());
            assertEquals(10F, player.getPlayerMeta().getAdditionalHearts(), 0.01F);

            player.maxHealth = 100;
            player.setAdditionalHearts(1400);
            assertEquals(1400F, player.getAdditionalHearts());
            assertEquals(20F, player.getPlayerMeta().getAdditionalHearts());

            player.setAdditionalHearts(0);
            assertEquals(0F, player.getPlayerMeta().getAdditionalHearts());
        } finally {
            player.remove();
        }
    }

    @Test
    void absorptionTakesDamageInFull() {
        TestPlayer player = new TestPlayer();
        try {
            player.maxHealth = 1215;
            player.setAdditionalHearts(365);
            player.damage(new Damage(DamageType.GENERIC, null, null, null, 300));
            assertEquals(65F, player.getAdditionalHearts(), 0.01F);
            assertEquals(100F, player.getHealth());
        } finally {
            player.remove();
        }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private float maxHealth;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "StatsTest"), new PlayerConnection() {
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
        public float getMaxHealth() {
            return maxHealth;
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
