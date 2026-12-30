package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryCatalog;
import net.swofty.type.skyblockgeneric.accessory.AccessoryPower;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.collection.CustomCollectionAward;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static net.swofty.type.skyblockgeneric.accessory.AccessoryBagService.PlaceResult.BAG_FULL;
import static net.swofty.type.skyblockgeneric.accessory.AccessoryBagService.PlaceResult.PLACED;
import static org.junit.jupiter.api.Assertions.*;

class CentauriAccessoryMaximizerTest {
    private static final int[] COLLECTION_TIERS = {250, 750, 1_500, 2_500, 5_000, 25_000, 100_000, 250_000};
    private static final int DEFAULT_SLOTS = 18;
    private final Map<CustomCollectionAward, Map.Entry<ItemType, Integer>> awards = new HashMap<>();
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(CentauriAccessoryMaximizerTest.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_HUB : null));
        AccessoryRegistry.load(new File("../configuration/skyblock/accessories.yml"));
        for (File file : YamlFileUtils.getYamlFiles(new File("../configuration/skyblock/items/accessories"))) {
            for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items")) {
                ItemConfigParser.parseItem(item);
            }
        }
    }

    @BeforeEach
    void createPlayer() {
        awards.putAll(CustomCollectionAward.AWARD_CACHE);
        for (int tier = 0; tier < COLLECTION_TIERS.length; tier++) {
            CustomCollectionAward.AWARD_CACHE.put(CustomCollectionAward.values()[CustomCollectionAward.ACCESSORY_BAG.ordinal() + tier],
                    Map.entry(ItemType.REDSTONE, COLLECTION_TIERS[tier]));
        }
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanup() {
        CustomCollectionAward.AWARD_CACHE.clear();
        CustomCollectionAward.AWARD_CACHE.putAll(awards);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void theSlotsAreTheOnesFromCollectionJacobusAndElizabeth() {
        assertEquals(DEFAULT_SLOTS, AccessoryBagService.totalSlots(player));
        for (int tier = 0; tier < COLLECTION_TIERS.length; tier++) {
            player.getCollection().set(ItemType.REDSTONE, COLLECTION_TIERS[tier] - 1);
            assertEquals(6 * tier, AccessoryBagService.collectionSlots(player));
            player.getCollection().set(ItemType.REDSTONE, COLLECTION_TIERS[tier]);
            assertEquals(6 * (tier + 1), AccessoryBagService.collectionSlots(player));
        }
        player.getAccessoryPowers().setJacobusUpgrades(22);
        assertEquals(DEFAULT_SLOTS + 48 + 44, AccessoryBagService.totalSlots(player));
        CommunityUpgrades.complete(player, CommunityUpgrade.ACCESSORY_BAG);
        assertEquals(DEFAULT_SLOTS + 48 + 44 + 12, AccessoryBagService.totalSlots(player));
    }

    @Test
    void aFullBagTakesTwoMoreAfterAPurchase() {
        fillBag(DEFAULT_SLOTS);
        List<ItemType> next = AccessoryCatalog.best().subList(DEFAULT_SLOTS, DEFAULT_SLOTS + 3);
        for (int slot = 0; slot < next.size(); slot++) {
            player.getInventory().setItemStack(slot, new SkyBlockItem(next.get(slot)).getItemStack());
        }
        assertFalse(AccessoryBagService.hasFreeSlot(player));
        assertEquals(BAG_FULL, AccessoryBagService.placeFromInventory(player, 0));

        player.getAccessoryPowers().setJacobusUpgrades(1);
        assertEquals(PLACED, AccessoryBagService.placeFromInventory(player, 0));
        assertEquals(PLACED, AccessoryBagService.placeFromInventory(player, 1));
        assertEquals(BAG_FULL, AccessoryBagService.placeFromInventory(player, 2));
        assertEquals(next.get(2), new SkyBlockItem(player.getInventory().getItemStack(2)).getAttributeHandler().getPotentialType());
    }

    @Test
    void accessoriesBeyondTheUnlockedSlotsCanStillBeTakenOut() {
        fillBag(DEFAULT_SLOTS + 5);
        assertFalse(AccessoryBagService.hasFreeSlot(player));
        for (int slot = 0; slot < DEFAULT_SLOTS + 5; slot++) assertTrue(AccessoryBagService.takeOut(player, slot));
        assertTrue(player.getAccessoryBag().getAllAccessories().isEmpty());
        assertEquals(DEFAULT_SLOTS + 5, player.received.size());
    }

    @Test
    void maximizingFillsTheBagWithEveryFamilyOnce() {
        CentauriAccessoryMaximizer.maximize(player);

        List<SkyBlockItem> accessories = player.getAccessoryBag().getAllAccessories();
        assertEquals(AccessoryCatalog.best().size(), accessories.size());
        assertEquals(accessories.size(), player.getAccessoryBag().getUniqueAccessories().size());
        assertTrue(accessories.size() <= AccessoryBagService.totalSlots(player));
        assertTrue(AccessoryCatalog.best().contains(ItemType.HONEYCOMB_ARTIFACT), "gives power without having an effect yet");
        assertEquals(DEFAULT_SLOTS + 48 + 198 + 12, AccessoryBagService.totalSlots(player));
        assertTrue(player.getAccessoryPowers().isMetMaxwell());
        for (SkyBlockItem accessory : accessories) {
            Rarity rarity = accessory.getAttributeHandler().getRarity();
            assertEquals(rarity != Rarity.DIVINE, accessory.getAttributeHandler().isRecombobulated());
            assertEquals(AccessoryPower.rarityOf(accessory).isAtLeast(Rarity.LEGENDARY),
                    ItemModifier.ACCESSORY_ENRICHMENT.countOn(accessory) == 1);
        }
        assertEquals(player.getMagicalPower() / 10 + accessories.stream()
                .filter(accessory -> AccessoryPower.rarityOf(accessory).isAtLeast(Rarity.LEGENDARY)).count(), player.getTuningPoints());
        assertEquals(1, player.recalculations);

        int power = player.getMagicalPower();
        CentauriAccessoryMaximizer.maximize(player);
        assertEquals(accessories.size(), player.getAccessoryBag().getAllAccessories().size());
        assertEquals(power, player.getMagicalPower());
        assertTrue(player.received.isEmpty());
    }

    @Test
    void maximizingReturnsWhatItReplacesAndKeepsTheRest() {
        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        SkyBlockItem relic = new SkyBlockItem(ItemType.SPEED_RELIC);
        ItemModifier.CRITICAL_DAMAGE_ENRICHMENT.applyTo(relic);
        bag.add(relic);
        bag.add(new SkyBlockItem(ItemType.BAT_TALISMAN));
        bag.add(new SkyBlockItem(ItemType.WOLF_TALISMAN));
        for (int slot = 1; slot < 36; slot++) player.getInventory().setItemStack(slot, ItemStack.of(Material.STONE));

        CentauriAccessoryMaximizer.maximize(player);

        assertSame(relic, bag.getInSlot(0));
        assertTrue(relic.getAttributeHandler().isRecombobulated());
        assertEquals(ItemModifier.CRITICAL_DAMAGE_ENRICHMENT, ItemModifier.appliedOf(relic, ItemModifier.Group.ENRICHMENT));
        assertEquals(AccessoryCatalog.best().size(), bag.getAllAccessories().size());
        List<ItemType> returned = new ArrayList<>(player.received);
        player.getStash().getItemStash().forEach(item -> returned.add(item.getAttributeHandler().getPotentialType()));
        assertEquals(1, player.received.size());
        assertEquals(2, returned.size());
        assertTrue(returned.containsAll(List.of(ItemType.BAT_TALISMAN, ItemType.WOLF_TALISMAN)));
    }

    @Test
    void nothingIsReplacedWithoutRoomForTheOldAccessory() {
        player.getAccessoryBag().add(new SkyBlockItem(ItemType.BAT_TALISMAN));
        for (int slot = 0; slot < 36; slot++) player.getInventory().setItemStack(slot, ItemStack.of(Material.STONE));
        while (player.getStash().addToItemStash(new SkyBlockItem(ItemType.SPEED_RING))) ;

        CentauriAccessoryMaximizer.maximize(player);

        assertEquals(ItemType.BAT_TALISMAN, player.getAccessoryBag().getInSlot(0).getAttributeHandler().getPotentialType());
    }

    private void fillBag(int amount) {
        AccessoryCatalog.best().subList(0, amount).forEach(type -> player.getAccessoryBag().add(new SkyBlockItem(type)));
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private final List<ItemType> received = new ArrayList<>();
        private int recalculations;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "MaximizerTest"), new PlayerConnection() {
                @Override
                public void sendPacket(SendablePacket packet) {
                }

                @Override
                public SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        /** The lore an item is given on the way needs the loaded collections. */
        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(item.getAttributeHandler().getPotentialType());
            getInventory().addItemStack(item.getItemStack());
        }

        /** Asked for once by every recalculation of the accessory statistics. */
        @Override
        public List<SkyBlockItem> getEffectiveAccessories() {
            recalculations++;
            return super.getEffectiveAccessories();
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
