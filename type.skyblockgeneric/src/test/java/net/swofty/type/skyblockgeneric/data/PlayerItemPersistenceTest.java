package net.swofty.type.skyblockgeneric.data;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.coordinate.Point;
import net.minestom.server.instance.Instance;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.chest.SingleChest;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointInventory;
import net.swofty.type.skyblockgeneric.gui.inventories.GUIChest;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.user.SkyBlockInventory;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class PlayerItemPersistenceTest {
    private static Instance instance;
    private final List<TestPlayer> players = new ArrayList<>();
    private TestPlayer player;
    private SkyBlockDataHandler handler;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
    }

    @BeforeEach
    void createPlayer() {
        player = join();
        handler = SkyBlockDataHandler.getUser(player.getUuid());
    }

    @AfterEach
    void cleanup() {
        for (TestPlayer joined : players) {
            HypixelInventoryGUI.GUI_MAP.remove(joined.getUuid());
            PlayerItemOrigin.clearCache(joined.getUuid());
            PlayerDataService.evict(SkyBlockDomain.KEY, joined.getUuid());
        }
    }

    @Test
    void savingKeepsTheEquippedNecklace() {
        inventory().setNecklace(new SkyBlockItem(ItemType.STICK).toUnderstandable());

        handler.attachToPlayer();
        handler.runOnSave(player);

        assertEquals(ItemType.STICK, new SkyBlockItem(inventory().getNecklace()).getAttributeHandler().getPotentialType());
    }

    @Test
    void savingBeforeTheProfileIsAppliedKeepsTheStoredInventory() {
        inventory().getItems().put(3, new SkyBlockItem(ItemType.STICK).toUnderstandable());

        handler.runOnSave(player);

        assertEquals(1, inventory().getItems().size());
    }

    @Test
    void savingAfterTheProfileIsDetachedKeepsTheStoredInventory() {
        player.getInventory().setItemStack(3, new SkyBlockItem(ItemType.STICK).getItemStack());
        handler.attachToPlayer();
        handler.runOnSave(player);

        handler.detachFromPlayer();
        player.getInventory().clear();
        handler.runOnSave(player);

        assertTrue(inventory().getItems().containsKey(3));
    }

    @Test
    void releasingMenusClosesTheOpenViewExactlyOnce() {
        RecordingView view = new RecordingView();
        player.openView(view);

        player.releaseMenuItems();
        player.releaseMenuItems();

        assertEquals(1, view.closes);
        assertNull(player.getOpenInventory());
        assertTrue(ViewNavigator.find(player).isEmpty());
    }

    @Test
    void releasingMenusReturnsTheCursorAndTheCraftingGrid() {
        player.getInventory().setCursorItem(uneditable(Material.STONE));
        player.getInventory().setItemStack(37, uneditable(Material.DIRT));

        player.releaseMenuItems();

        List<Material> carried = IntStream.range(0, 36)
                .mapToObj(slot -> player.getInventory().getItemStack(slot).material()).toList();
        assertTrue(carried.contains(Material.STONE));
        assertTrue(carried.contains(Material.DIRT));
        assertTrue(player.getInventory().getCursorItem().isAir());
        assertTrue(player.getInventory().getItemStack(37).isAir());
    }

    @Test
    void takingItemsFromSacksOnlyRemovesTheRequestedAmount() {
        player.getSackItems().set(ItemType.STICK, 500);

        assertTrue(player.removeItemFromPlayer(ItemType.STICK, 20));

        assertEquals(480, player.getSackItems().getAmount(ItemType.STICK));
    }

    @Test
    void viewersOfTheSameChestShareItsContents() {
        Point position = new BlockVec(1, 40, 1);
        new SingleChest(instance, position).setItem(0, ItemStack.of(Material.DIAMOND, 5));
        TestPlayer second = join();
        GUIChest firstView = new GUIChest(new SingleChest(instance, position));
        GUIChest secondView = new GUIChest(new SingleChest(instance, position));
        firstView.open(player);
        secondView.open(second);

        assertSame(firstView.getInventory(), secondView.getInventory());

        firstView.getInventory().setItemStack(0, ItemStack.AIR);
        player.releaseMenuItems();
        second.releaseMenuItems();

        assertTrue(new SingleChest(instance, position).getItem(0).isAir());
    }

    @Test
    void quittingRightAfterOpeningAChestKeepsItsContents() {
        Point position = new BlockVec(3, 40, 3);
        new SingleChest(instance, position).setItem(0, ItemStack.of(Material.DIAMOND, 5));

        new GUIChest(new SingleChest(instance, position)).open(player);
        player.releaseMenuItems();

        assertEquals(5, new SingleChest(instance, position).getItem(0).amount());
    }

    @Test
    void quittingWithAnOpenChestStoresWhatWasTaken() {
        Point position = new BlockVec(2, 40, 2);
        new SingleChest(instance, position).setItem(0, ItemStack.of(Material.DIAMOND, 5));
        GUIChest view = new GUIChest(new SingleChest(instance, position));
        view.open(player);
        view.getInventory().setItemStack(0, ItemStack.AIR);

        player.releaseMenuItems();

        assertTrue(new SingleChest(instance, position).getItem(0).isAir());
    }

    private SkyBlockInventory inventory() {
        return handler.get(SkyBlockDataHandler.Data.INVENTORY, DatapointInventory.class).getValue();
    }

    private static ItemStack uneditable(Material material) {
        return ItemStacks.notEditable(new SkyBlockItem(ItemType.get(material.key().value())).getItemStackBuilder()).build();
    }

    private TestPlayer join() {
        TestPlayer joined = new TestPlayer();
        players.add(joined);
        PlayerDataService.store(SkyBlockDomain.KEY, joined.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(joined.getUuid(), UUID.randomUUID()));
        return joined;
    }

    private static final class RecordingView extends StatelessView {
        private int closes;

        @Override
        public ViewConfiguration<DefaultState> configuration() {
            return new ViewConfiguration<>(Text.of("Test"), InventoryType.CHEST_1_ROW);
        }

        @Override
        public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        }

        @Override
        public void onClose(DefaultState state, ViewContext ctx, ViewSession.CloseReason reason) {
            closes++;
        }
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "PersistenceTest"), new PlayerConnection() {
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
        public Instance getInstance() {
            return instance;
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            getInventory().addItemStack(item.getItemStack());
        }
    }
}
