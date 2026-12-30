package net.swofty.type.hub.gui.kat;

import net.minestom.server.MinecraftServer;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.hub.npcs.NPCKat;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemUpdater;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class GUIKatTest {
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("pets", "compactedItems", "vanilla/items/hostileMobDrops")) {
            ((List<Map<String, Object>>) YamlFileUtils.loadYaml(
                    new File("../configuration/skyblock/items/" + file + ".yml")).get("items")).forEach(ItemConfigParser::parseItem);
        }
    }

    @BeforeEach
    void placeAPet() {
        player = new TestPlayer();
        SkyBlockDataHandler data = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data key : SkyBlockDataHandler.Data.values()) data.get(key).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), data);

        player.openView(new GUIKat(new NPCKat()));
        assertEquals(Material.RED_TERRACOTTA, menu().getItemStack(22).material());
        SkyBlockItem pet = new SkyBlockItem(ItemType.ZOMBIE_PET);
        pet.getAttributeHandler().setRarity(Rarity.EPIC);
        menu().setItemStack(13, PlayerItemUpdater.playerUpdate(player, pet.getItemStack()).build());
        ViewNavigator.get(player).getCurrentSession().render();
    }

    @AfterEach
    void leave() {
        ViewNavigator.remove(player);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    private Inventory menu() {
        return (Inventory) player.getOpenInventory();
    }

    private void click(int slot) {
        ViewNavigator.get(player).getCurrentSession()
                .onPreClickEvent(new InventoryPreClickEvent(menu(), player, new Click.Left(slot)));
    }

    private void pay() {
        player.setCoins(5_000);
        player.addAndUpdateItem(new SkyBlockItem(ItemType.ENCHANTED_ROTTEN_FLESH, 8));
        ViewNavigator.get(player).getCurrentSession().render();
    }

    private int petsInInventory() {
        return player.getAmountInInventory(ItemType.ZOMBIE_PET);
    }

    @Test
    void kattingTakesThePetAndThePaymentOnce() {
        pay();
        assertEquals(Material.GREEN_TERRACOTTA, menu().getItemStack(22).material());
        click(22);
        assertEquals(0, petsInInventory());
        click(11);
        assertEquals(0, petsInInventory());
        assertNotNull(player.getKatData().getPet());
        assertEquals(15, player.getCoins());
        assertEquals(0, player.getAmountInInventory(ItemType.ENCHANTED_ROTTEN_FLESH));
    }

    @Test
    void cancellingReturnsThePetExactlyOnce() {
        pay();
        click(22);
        ViewNavigator.remove(player);
        assertEquals(1, petsInInventory());
        assertNull(player.getKatData().getPet());
        assertEquals(5_000, player.getCoins());
    }

    @Test
    void withoutPaymentThePetStaysInTheMenuAndReturnsOnClose() {
        click(22);
        assertEquals(0, petsInInventory());
        assertNotEquals(ItemStack.AIR, menu().getItemStack(13));
        ViewNavigator.remove(player);
        assertEquals(1, petsInInventory());
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "KatTest"), new PlayerConnection() {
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
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return 20;
                }
            };
        }
    }
}
