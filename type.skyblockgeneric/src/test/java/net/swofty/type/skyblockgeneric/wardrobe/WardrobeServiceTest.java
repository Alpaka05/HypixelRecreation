package net.swofty.type.skyblockgeneric.wardrobe;

import java.time.Duration;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.minestom.server.MinecraftServer;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.user.categories.Rank;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointLoadouts;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointWardrobe;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.loadout.LoadoutManager;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WardrobeServiceTest {
    private static final ItemType[] DIAMOND = {ItemType.DIAMOND_HELMET, ItemType.DIAMOND_CHESTPLATE,
            ItemType.DIAMOND_LEGGINGS, ItemType.DIAMOND_BOOTS};
    private static final ItemType[] IRON = {ItemType.IRON_HELMET, ItemType.IRON_CHESTPLATE,
            ItemType.IRON_LEGGINGS, ItemType.IRON_BOOTS};
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        Map<String, Object> root = YamlFileUtils.loadYaml(
                Path.of("../configuration/skyblock/items/equipment/arachne.yml").toFile());
        for (Map<String, Object> item : (List<Map<String, Object>>) root.get("items")) ItemConfigParser.parseItem(item);
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner the data is not written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void slotsFollowTheRank() {
        assertEquals(List.of(4, 6, 10, 14, 18), List.of(Rank.DEFAULT, Rank.VIP, Rank.VIP_PLUS, Rank.MVP, Rank.MVP_PLUS)
                .stream().map(WardrobeService::rankSlots).toList());
    }

    @Test
    void switchingBetweenSlotsKeepsEveryPieceInItsSlot() {
        store(0, DIAMOND);
        store(1, IRON);

        for (int slot : new int[]{0, 1, 0, 1}) {
            assertTrue(WardrobeService.equip(player, slot));
            assertEquals(1, owned(ItemType.DIAMOND_HELMET));
            assertEquals(1, owned(ItemType.IRON_HELMET));
        }
        WardrobeService.unequip(player);

        assertTrue(player.getHelmet().isAir());
        assertEquals(ItemType.DIAMOND_BOOTS, type(set(0).getPieces()[3]));
        assertEquals(ItemType.IRON_BOOTS, type(set(1).getPieces()[3]));
        assertTrue(player.received.isEmpty());
    }

    @Test
    void looseArmorReturnsToTheInventory() {
        store(0, DIAMOND);
        player.setHelmet(new SkyBlockItem(ItemType.IRON_HELMET).getItemStack());

        WardrobeService.equip(player, 0);

        assertEquals(List.of(ItemType.IRON_HELMET), player.received);
        assertEquals(1, owned(ItemType.IRON_HELMET));
    }

    @Test
    void armorHiddenInTheEquippedSlotByOlderVersionsIsHandedBack() {
        store(0, IRON);
        WardrobeService.data(player).setEquippedSlot(0);
        player.setHelmet(new SkyBlockItem(ItemType.DIAMOND_HELMET).getItemStack());

        WardrobeService.unequip(player);

        assertEquals(List.of(IRON), player.received);
        assertEquals(ItemType.DIAMOND_HELMET, type(set(0).getPieces()[0]));
    }

    @Test
    void emptySlotTakesOverTheWornSet() {
        assertFalse(WardrobeService.equip(player, 2));
        player.setHelmet(new SkyBlockItem(ItemType.DIAMOND_HELMET).getItemStack());

        assertTrue(WardrobeService.equip(player, 2));

        assertEquals(2, WardrobeService.data(player).getEquippedSlot());
        assertEquals(1, owned(ItemType.DIAMOND_HELMET));
    }

    @Test
    void loadoutsMoveArmorAndEquipmentInsteadOfCopyingThem() {
        store(0, DIAMOND);
        store(1, IRON);
        DatapointLoadouts.LoadoutsData data = LoadoutManager.data(player);
        data.getEquipmentSets()[0].getPieces()[1] = new SkyBlockItem(ItemType.ARACHNE_CLOAK);
        data.getEquipmentSets()[1].getPieces()[2] = new SkyBlockItem(ItemType.ARACHNE_BELT);
        for (int i = 0; i < 2; i++) {
            data.getLoadouts()[i].setArmorSet(i);
            data.getLoadouts()[i].setEquipmentSet(i);
        }

        for (int index : new int[]{0, 1, 0, 1, 1}) {
            assertTrue(LoadoutManager.equip(player, index));
            assertEquals(1, owned(ItemType.DIAMOND_CHESTPLATE));
            assertEquals(1, owned(ItemType.IRON_CHESTPLATE));
            assertEquals(1, owned(ItemType.ARACHNE_CLOAK));
            assertEquals(1, owned(ItemType.ARACHNE_BELT));
        }
        assertEquals(ItemType.ARACHNE_BELT, type(LoadoutManager.currentEquipment(player, 2)));
        assertTrue(LoadoutManager.currentEquipment(player, 1).isAir());
    }

    @Test
    void slotUpgradesCostGemsAndTakeSixDays() {
        long sixDays = Duration.ofDays(6).toMillis();
        assertFalse(WardrobeService.isUnlocked(18, player));
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.ARMOR_WARDROBE, 0));
        assertFalse(CommunityUpgrades.start(player, CommunityUpgrade.LOADOUTS, 0));
        assertFalse(CommunityUpgrades.claim(player, CommunityUpgrade.ARMOR_WARDROBE, sixDays - 1));
        assertTrue(CommunityUpgrades.claim(player, CommunityUpgrade.ARMOR_WARDROBE, sixDays));

        assertTrue(WardrobeService.isUnlocked(18, player));
        assertFalse(CommunityUpgrades.start(player, CommunityUpgrade.ARMOR_WARDROBE, 0));
        player.gems = 300;
        assertTrue(CommunityUpgrades.start(player, CommunityUpgrade.ARMOR_WARDROBE, 0));
        assertEquals(50, player.gems);
    }

    private void store(int slot, ItemType... pieces) {
        for (int i = 0; i < 4; i++) set(slot).getPieces()[i] = new SkyBlockItem(pieces[i]);
    }

    private DatapointWardrobe.ArmorSet set(int slot) {
        return WardrobeService.data(player).getSets()[slot];
    }

    private static ItemType type(SkyBlockItem item) {
        return item == null ? null : item.getAttributeHandler().getPotentialType();
    }

    private long owned(ItemType type) {
        List<SkyBlockItem> items = new ArrayList<>(List.of(player.getArmor()));
        for (DatapointWardrobe.ArmorSet set : WardrobeService.data(player).getSets()) items.addAll(java.util.Arrays.asList(set.getPieces()));
        for (DatapointLoadouts.EquipmentSet set : LoadoutManager.data(player).getEquipmentSets()) items.addAll(java.util.Arrays.asList(set.getPieces()));
        for (int i = 0; i < 4; i++) items.add(LoadoutManager.currentEquipment(player, i));
        return items.stream().filter(item -> type(item) == type).count()
                + player.received.stream().filter(received -> received == type).count();
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final List<ItemType> received = new ArrayList<>();
        private int gems;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "WardrobeTest"), new PlayerConnection() {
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
        public Rank getRank() {
            return Rank.MVP_PLUS;
        }

        @Override
        public Integer getGems() {
            return gems;
        }

        @Override
        public void setGems(int gems) {
            this.gems = gems;
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(type(item));
        }
    }
}
