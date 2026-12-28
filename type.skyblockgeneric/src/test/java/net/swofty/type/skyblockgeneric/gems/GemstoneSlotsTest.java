package net.swofty.type.skyblockgeneric.gems;

import net.minestom.server.MinecraftServer;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeGemData;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GemstoneSlotsTest {
    private static final ItemType HELMET = ItemType.CRIMSON_HELMET;
    private static final int SAPPHIRE_SLOT = 0;
    private static final int COMBAT_SLOT = 1;

    private ConfigurableSkyBlockItem originalHelmet;
    private TestPlayer player;
    private SkyBlockItem helmet;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createHelmet() {
        originalHelmet = ConfigurableSkyBlockItem.getFromID(HELMET.name());
        ItemConfigParser.parseItem(Map.of("id", HELMET.name(), "material", "LEATHER_HELMET", "rarity", "LEGENDARY",
                "components", List.of(
                        Map.of("id", "STANDARD_ITEM", "standard_item_type", "HELMET"),
                        Map.of("id", "GEMSTONE", "gemstone_slots", List.of(
                                Map.of("gemstone", "SAPPHIRE"),
                                Map.of("gemstone", "COMBAT", "coins", 1000, "items", List.of("FINE_JASPER_GEM:2"))))))).register();
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        helmet = new SkyBlockItem(HELMET);
        helmet.getAttributeHandler().setRarity(Rarity.LEGENDARY);
    }

    @AfterEach
    void cleanup() {
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        if (originalHelmet != null) originalHelmet.register();
        else new ConfigurableSkyBlockItem(HELMET.name(), Material.LEATHER_HELMET, List.of(), Map.of()).register();
    }

    @Test
    void unlockingTakesTheCoinsAndTheGemstones() {
        player.getSackItems().increase(ItemType.FINE_JASPER_GEM, 3);
        player.coins = 999;
        assertFalse(GemstoneSlots.unlock(player, helmet, COMBAT_SLOT));
        assertEquals(3, player.getSackItems().getAmount(ItemType.FINE_JASPER_GEM));

        player.coins = 1500;
        assertTrue(GemstoneSlots.unlock(player, helmet, COMBAT_SLOT));
        assertEquals(500, player.coins);
        assertEquals(1, player.getSackItems().getAmount(ItemType.FINE_JASPER_GEM));
        assertFalse(GemstoneSlots.unlock(player, helmet, COMBAT_SLOT));
        assertEquals(500, player.coins);
    }

    @Test
    void missingGemstonesKeepTheCoins() {
        player.coins = 5000;
        assertFalse(GemstoneSlots.unlock(player, helmet, COMBAT_SLOT));
        assertEquals(5000, player.coins);
    }

    @Test
    void gemstonesOnlyFitOpenSlotsOfTheirType() {
        assertTrue(GemstoneSlots.apply(player, helmet, SAPPHIRE_SLOT, ItemType.ROUGH_SAPPHIRE_GEM));
        assertEquals(-1, GemstoneSlots.findEmptySlot(helmet, ItemType.ROUGH_JASPER_GEM));

        helmet.getAttributeHandler().getGemData().unlockSlot(COMBAT_SLOT);
        assertEquals(COMBAT_SLOT, GemstoneSlots.findEmptySlot(helmet, ItemType.ROUGH_JASPER_GEM));
        assertFalse(GemstoneSlots.apply(player, helmet, COMBAT_SLOT, ItemType.ROUGH_JADE_GEM));
        assertFalse(GemstoneSlots.apply(player, helmet, COMBAT_SLOT, ItemType.STICK));
    }

    @Test
    void replacingPaysTheRemovalPriceAndReturnsTheOldGemstone() {
        GemstoneSlots.apply(player, helmet, SAPPHIRE_SLOT, ItemType.FINE_SAPPHIRE_GEM);
        player.coins = 9_999;
        assertFalse(GemstoneSlots.apply(player, helmet, SAPPHIRE_SLOT, ItemType.PERFECT_SAPPHIRE_GEM));
        assertEquals(ItemType.FINE_SAPPHIRE_GEM, GemstoneSlots.getGem(helmet, SAPPHIRE_SLOT));

        player.coins = 510_000;
        assertTrue(GemstoneSlots.apply(player, helmet, SAPPHIRE_SLOT, ItemType.PERFECT_SAPPHIRE_GEM));
        assertEquals(500_000, player.coins);
        assertTrue(GemstoneSlots.remove(player, helmet, SAPPHIRE_SLOT));
        assertEquals(0, player.coins);
        assertNull(GemstoneSlots.getGem(helmet, SAPPHIRE_SLOT));
        assertFalse(GemstoneSlots.remove(player, helmet, SAPPHIRE_SLOT));
        assertEquals(List.of(ItemType.FINE_SAPPHIRE_GEM, ItemType.PERFECT_SAPPHIRE_GEM), player.received);
    }

    @Test
    void savedSlotsThatUsedToCostCoinsAreOpenOnceTheyAreFree() {
        helmet.getAttributeHandler().setGemData(new ItemAttributeGemData().loadFromString("0:null:false,1:null:false"));

        GemstoneSlots.initialize(helmet);

        assertTrue(GemstoneSlots.isUnlocked(helmet, SAPPHIRE_SLOT));
        assertFalse(GemstoneSlots.isUnlocked(helmet, COMBAT_SLOT));
        assertEquals(2, helmet.getAttributeHandler().getGemData().slots.size());
    }

    @Test
    void wornGemstonesReachTheTotalsAndScaleWithTheRecombobulatedRarity() {
        PlayerItemOrigin.setCache(player.getUuid(), new PlayerItemOrigin.OriginCache(
                new HashMap<>(Map.of(PlayerItemOrigin.HELMET, helmet))));
        double withoutGems = armor(ItemStatistic.STRENGTH);
        GemstoneSlots.apply(player, helmet, SAPPHIRE_SLOT, ItemType.PERFECT_SAPPHIRE_GEM);
        helmet.getAttributeHandler().getGemData().unlockSlot(COMBAT_SLOT);
        GemstoneSlots.apply(player, helmet, COMBAT_SLOT, ItemType.PERFECT_JASPER_GEM);

        assertEquals(13, armor(ItemStatistic.STRENGTH) - withoutGems);
        assertEquals(24, armor(ItemStatistic.INTELLIGENCE));

        helmet.getAttributeHandler().setRecombobulated(true);
        assertEquals(16, armor(ItemStatistic.STRENGTH) - withoutGems);
        assertEquals(30, armor(ItemStatistic.INTELLIGENCE));
    }

    @Test
    void theLoreShowsTheSlotTypeInTheColoursOfTheGemstone() {
        helmet.getAttributeHandler().getGemData().unlockSlot(COMBAT_SLOT);
        GemstoneSlots.apply(player, helmet, COMBAT_SLOT, ItemType.FINE_JASPER_GEM);

        assertEquals("Gemstones: [" + ((net.kyori.adventure.text.TextComponent) ItemStatistic.INTELLIGENCE.getSymbol().getSprite()).content() + "] [⚔]",
                GemstoneSlots.getLore(helmet).plain());
    }

    private double armor(ItemStatistic statistic) {
        return player.getStatistics().wornArmorStatistics(type -> type == HELMET).getOverall(statistic);
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final List<ItemType> received = new ArrayList<>();
        private double coins;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "GemstoneTest"), new PlayerConnection() {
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
        public double getCoins() {
            return coins;
        }

        @Override
        public void setCoins(double amount) {
            coins = amount;
        }

        @Override
        public void addAndUpdateItem(ItemType item) {
            received.add(item);
        }
    }
}
