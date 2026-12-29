package net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.storage;

import net.minestom.server.MinecraftServer;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointStorage;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnderChestPagesTest {
    private SkyBlockPlayer player;
    private DatapointStorage.PlayerStorage storage;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createPlayer() {
        player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "EnderChestTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
        storage = handler.get(SkyBlockDataHandler.Data.STORAGE, DatapointStorage.class).getValue();
    }

    @AfterEach
    void removePlayer() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void everyTierUnlocksOnePage() {
        assertEquals(Set.of(1), EnderChestPages.accessible(player));
        CommunityUpgrades.start(player, CommunityUpgrade.ENDER_CHEST_PAGES, 0);
        assertTrue(CommunityUpgrades.claim(player, CommunityUpgrade.ENDER_CHEST_PAGES, System.currentTimeMillis()));
        assertEquals(Set.of(1, 2), EnderChestPages.accessible(player));
    }

    @Test
    void olderPagesStayOpenWhileTheyHoldItems() {
        storage.addPage(2);
        storage.addPage(5);
        SkyBlockItem[] items = new SkyBlockItem[45];
        items[0] = new SkyBlockItem(Material.AIR);
        items[44] = new SkyBlockItem(Material.STONE);
        storage.setItems(5, items);
        storage.setItems(2, new SkyBlockItem[]{new SkyBlockItem(Material.AIR)});

        assertEquals(Set.of(1, 5), EnderChestPages.accessible(player));
        assertSame(items, storage.getPage(5).getItems());
        assertTrue(storage.hasPage(2));
    }
}
