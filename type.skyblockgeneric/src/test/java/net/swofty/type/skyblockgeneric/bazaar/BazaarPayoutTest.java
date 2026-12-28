package net.swofty.type.skyblockgeneric.bazaar;

import net.minestom.server.MinecraftServer;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.bazaar.OrderExpiredBazaarTransaction;
import net.swofty.commons.skyblock.bazaar.SuccessfulBazaarTransaction;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.CompletedBazaarTransaction;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BazaarPayoutTest {
    private static final int MENU_SLOTS = 24;
    private TestPlayer player;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        BazaarRegistry.loadAll(new File("../configuration/skyblock/bazaar.yml"));
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void removePlayer() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void everyProductIsListedOnceAndEverySetFitsTheMenu() {
        Set<String> ids = new HashSet<>();
        for (BazaarCategories category : BazaarCategories.values()) {
            assertFalse(category.getItems().isEmpty());
            assertTrue(category.getItems().size() <= MENU_SLOTS, category.name());
            category.getItems().stream().flatMap(BazaarItemSet::allProducts).forEach(product -> {
                assertTrue(ids.add(product.id()), product.id());
                assertEquals(category, BazaarRegistry.getCategory(product));
            });
        }
        assertTrue(ids.containsAll(List.of("GUNPOWDER", "SULPHUR", "RAW_RABBIT", "BOOSTER_COOKIE", "DERELICT_ASHE",
                "ESSENCE_CRIMSON", "ENCHANTMENT_SMITE_7", "RECOMBOBULATOR_3000", "FINE_RUBY_GEM")));
    }

    @Test
    void booksAreOnlySoldAsTheirOwnEnchantmentAndLevel() {
        BazaarProduct smite = BazaarRegistry.getProduct("ENCHANTMENT_SMITE_6");
        assertNotNull(smite);
        assertTrue(smite.matches(smite.createItem()));
        assertEquals(smite, BazaarRegistry.getProduct(smite.createItem()));
        assertFalse(smite.matches(BazaarRegistry.getProduct("ENCHANTMENT_SMITE_7").createItem()));

        SkyBlockItem combined = smite.createItem();
        combined.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.LOOTING, 4));
        assertNull(BazaarRegistry.getProduct(combined));
    }

    @Test
    void sellingTakesExactlyTheChosenAmount() {
        BazaarProduct rod = BazaarProduct.of(ItemType.BLAZE_ROD);
        put(0, ItemType.BLAZE_ROD, 40);
        put(5, ItemType.BLAZE_ROD, 40);
        put(6, ItemType.BONE, 40);

        assertFalse(rod.take(player, 81));
        assertEquals(80, rod.amountHeldBy(player));
        assertTrue(rod.take(player, 50));
        assertEquals(30, rod.amountHeldBy(player));
        assertEquals(40, BazaarProduct.of(ItemType.BONE).amountHeldBy(player));
    }

    @Test
    void anExpiredBuyOrderReturnsCoinsButNoItems() {
        BazaarAwarder.Claim claim = claim(CompletedBazaarTransaction.expired("a", order("BUY", 10, 7)));
        assertEquals(70, claim.coins());
        assertEquals(0, claim.items());
        assertEquals(70, player.coins);
    }

    @Test
    void anExpiredSellOfferReturnsTheItems() {
        BazaarAwarder.Claim claim = claim(CompletedBazaarTransaction.expired("a", order("SELL", 10, 100)));
        assertEquals(0, claim.coins());
        assertEquals(100, claim.items());
        assertEquals(100, player.received);
    }

    @Test
    void aFilledBuyOrderGivesItemsAndTheSavedCoinsOnce() {
        CompletedBazaarTransaction bought = CompletedBazaarTransaction.buy("a", trade(8, 10, 5));
        claim(bought);
        claim(bought);
        assertEquals(5, player.received);
        assertEquals(10, player.coins);
    }

    @Test
    void aSoldOfferPaysTheEarningsAfterTax() {
        assertEquals(40 - 0.5, claim(CompletedBazaarTransaction.sell("a", trade(8, 10, 5))).coins());
    }

    @Test
    void itemsThatDoNotFitStayClaimable() {
        for (int slot = 1; slot < 36; slot++) {
            player.getInventory().setItemStack(slot, ItemStack.of(Material.DIRT));
        }
        CompletedBazaarTransaction bought = CompletedBazaarTransaction.buy("a", trade(8, 10, 100));

        assertEquals(36, claim(bought).itemsLeft());
        assertEquals(64, player.received);
        assertEquals(200, player.coins);
        assertFalse(bought.isClaimed());

        claim(bought);
        assertEquals(100, player.received);
        assertEquals(200, player.coins);
        assertTrue(bought.isClaimed());
    }

    @Test
    void aTransactionThatIsDeliveredTwiceCountsOnce() {
        var transactions = BazaarAwarder.getTransactions(player);
        assertTrue(transactions.addTransaction(CompletedBazaarTransaction.buy("a", trade(8, 10, 5))));
        assertFalse(transactions.addTransaction(CompletedBazaarTransaction.buy("a", trade(8, 10, 5))));
        assertEquals(1, transactions.getUnclaimedCount());
    }

    private BazaarAwarder.Claim claim(CompletedBazaarTransaction transaction) {
        return BazaarAwarder.claim(player, List.of(transaction));
    }

    private void put(int slot, ItemType type, int amount) {
        player.getInventory().setItemStack(slot, new SkyBlockItem(type, amount).getItemStack().withAmount(amount));
    }

    private static OrderExpiredBazaarTransaction order(String side, double price, double quantity) {
        return new OrderExpiredBazaarTransaction(UUID.randomUUID(), "BLAZE_ROD", UUID.randomUUID(), UUID.randomUUID(),
                side, price, quantity, Instant.now());
    }

    private static SuccessfulBazaarTransaction trade(double price, double bid, double quantity) {
        return new SuccessfulBazaarTransaction("BLAZE_ROD", UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), price, bid, quantity, price * quantity * 0.0125, (bid - price) * quantity,
                UUID.randomUUID(), UUID.randomUUID(), Instant.now());
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private double coins;
        private int received;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "BazaarTest"), new PlayerConnection() {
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
        public void addAndUpdateItem(SkyBlockItem item) {
            received += item.getAmount();
        }

        @Override
        public void addCoins(double amount) {
            coins += amount;
        }
    }
}
