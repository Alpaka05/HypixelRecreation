package net.swofty.type.generic.scoreboard;

import net.minestom.server.MinecraftServer;
import net.minestom.server.entity.Player;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.text.Text;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HypixelScoreboardTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void moreLinesThanTheClientShowsKeepTheFooter() {
        Player player = new Player(new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        }, new GameProfile(UUID.randomUUID(), "Sidebar"));
        List<Text> lines = IntStream.range(0, 18).mapToObj(line -> Text.literal("Line " + line)).toList();
        HypixelScoreboard scoreboard = new HypixelScoreboard();

        scoreboard.update(player, Text.literal("Title"), lines);

        List<String> shown = scoreboard.getSidebar(player).getLines().stream()
                .sorted((first, second) -> Integer.compare(second.getLine(), first.getLine()))
                .map(line -> Text.component(line.getContent()).plain()).toList();
        assertEquals(15, shown.size());
        assertEquals("Line 0", shown.getFirst());
        assertEquals("Line 17", shown.getLast());
    }
}
