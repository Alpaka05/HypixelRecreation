package net.swofty.type.generic.user;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.GameMode;
import net.minestom.server.entity.attribute.Attribute;
import net.minestom.server.network.ConnectionState;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.packet.server.play.PlayerAbilitiesPacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HypixelPlayerFieldOfViewTest {
    private final List<PlayerAbilitiesPacket> abilities = new ArrayList<>();
    private PlayerConnection connection;
    private HypixelPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @BeforeEach
    void join() {
        connection = new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
                if (packet instanceof PlayerAbilitiesPacket sent) abilities.add(sent);
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        };
        player = new HypixelPlayer(connection, new GameProfile(UUID.randomUUID(), "FovTest"));
        connection.setServerState(ConnectionState.PLAY);
        abilities.clear();
    }

    @Test
    void theWalkingSpeedFollowsTheMovementSpeed() {
        speed(0.4);
        speed(0.4);
        assertEquals(List.of(0.4F), walkingSpeeds());
        speed(0.1);
        assertEquals(List.of(0.4F, 0.1F), walkingSpeeds());
    }

    @Test
    void sprintingStillWidensTheFieldOfView() {
        speed(0.4);
        player.setSprinting(true);
        assertEquals(List.of(0.4F), walkingSpeeds());
        assertEquals(0.52, player.getAttributeValue(Attribute.MOVEMENT_SPEED), 1e-6);
    }

    @Test
    void flyingAndGameModesKeepTheWalkingSpeed() {
        speed(0.4);
        player.setAllowFlying(true);
        player.setFlying(true);
        player.setFlying(false);
        player.setGameMode(GameMode.CREATIVE);
        player.setFlyingSpeed(0.2F);
        assertTrue(abilities.size() > 4);
        assertTrue(walkingSpeeds().stream().allMatch(speed -> speed == 0.4F));
    }

    @Test
    void aSpeedSetBeforeTheGameStartsIsSentWithTheFirstAbilities() {
        connection.setServerState(ConnectionState.CONFIGURATION);
        speed(0.4);
        assertEquals(List.of(), walkingSpeeds());
        connection.setServerState(ConnectionState.PLAY);
        player.refreshAbilities();
        assertEquals(List.of(0.4F), walkingSpeeds());
    }

    private void speed(double speed) {
        player.getAttribute(Attribute.MOVEMENT_SPEED).setBaseValue((float) speed);
    }

    private List<Float> walkingSpeeds() {
        return abilities.stream().map(PlayerAbilitiesPacket::walkingSpeed).toList();
    }
}
