package net.swofty.type.skyblockgeneric.romero;

import net.minestom.server.MinecraftServer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RomeroNPCTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void everyStepHasItsDialogues() {
        Set<String> keys = Arrays.stream(new RomeroNPC() {
        }.dialogues(null)).map(HypixelNPC.DialogueSet::key).collect(Collectors.toSet());
        for (RomeroStep step : RomeroStep.values()) {
            String prefix = "r-q" + step.number() + "-";
            for (String key : step == RomeroStep.WEDDING ? new String[]{"before-suit", "after-suit"} : new String[]{"start", "complete"}) {
                assertTrue(keys.contains(prefix + key), prefix + key);
            }
        }
        for (String key : new String[]{"r-q2-wrong-material", "r-q2-1-poppy", "r-q2-2-7-poppies", "r-q2-8-11-poppies",
                "r-q2-12-14-poppies", "r-q3-insufficient", "r-q3-enchanted-emerald", "r-q3-enchanted-block", "r-q3-block",
                "r-q4-red-mushroom", "r-q4-brown-mushroom", "r-q4-red-block", "r-q4-brown-block", "r-q4-enchanted-brown-block",
                "r-q5-wrong-potion", "r-q5-rabbit-not-6", "r-q5-no-coffee", "r-q6-flint", "r-q6-lava", "r-q7-low-int",
                "r-q7-mid-int", "r-q7-high-int", "r-q7-almost-genius", "r-q8-emerald", "romero-bring-item", "idle"}) {
            assertTrue(keys.contains(key), key);
        }
    }

    @Test
    void thirtyTurnsLeadFromTheFirstTalkToTheWedding() {
        SkyBlockPlayer player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "RomeroTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        }) {
            private final SkyBlockDataHandler handler = handler();

            @Override
            public SkyBlockDataHandler getSkyblockDataHandler() {
                return handler;
            }
        };
        for (RomeroStep step : RomeroStep.values()) {
            for (RomeroQuest.Phase phase : RomeroQuest.Phase.values()) {
                assertEquals(step, RomeroQuest.step(player));
                assertEquals(phase, RomeroQuest.phase(player));
                RomeroQuest.advance(player);
            }
        }
        assertNull(RomeroQuest.step(player));
        assertEquals(ItemType.WEDDING_RING_9, RomeroStep.WEDDING.ring());
    }

    private static SkyBlockDataHandler handler() {
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(UUID.randomUUID(), UUID.randomUUID());
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        return handler;
    }
}
