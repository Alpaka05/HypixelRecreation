package net.swofty.type.thepark.gui;

import net.minestom.server.MinecraftServer;
import net.minestom.server.event.inventory.InventoryOpenEvent;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.packet.server.play.SetSlotPacket;
import net.minestom.server.network.packet.server.play.WindowItemsPacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.HypixelDataHandler;
import net.swofty.type.generic.data.domain.AccountDomain;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.harp.HarpGame;
import net.swofty.type.skyblockgeneric.harp.HarpSong;
import net.swofty.type.skyblockgeneric.harp.HarpSongs;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarpViewTest {
    private static final int BUTTON_ROW = (HarpGame.ROWS - 1) * 9 + 1;

    private final AtomicInteger menuPackets = new AtomicInteger();
    private SkyBlockPlayer player;

    @BeforeAll
    static void initialize() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        setCollections(new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.WHEAT;
            }

            @Override
            public Text getName() {
                return Text.literal("Test");
            }

            @Override
            public ItemCollection[] getCollections() {
                return new ItemCollection[0];
            }
        });
    }

    @AfterAll
    static void forgetCollections() throws Exception {
        setCollections(null);
    }

    /** The collections are read from the server's directory, which is not the one tests run in. */
    private static void setCollections(CollectionCategory category) throws Exception {
        var field = CollectionCategories.class.getDeclaredField("category");
        field.setAccessible(true);
        for (CollectionCategories collection : CollectionCategories.values()) field.set(collection, category);
    }

    @BeforeEach
    void createPlayer() {
        player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "HarpTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
                if (packet instanceof SetSlotPacket || packet instanceof WindowItemsPacket) menuPackets.incrementAndGet();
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
        HypixelDataHandler account = HypixelDataHandler.initUserWithDefaultData(player.getUuid());
        for (HypixelDataHandler.Data data : HypixelDataHandler.Data.values()) account.get(data).setUser(null);
        PlayerDataService.store(AccountDomain.KEY, player.getUuid(), account);
    }

    @AfterEach
    void removePlayer() {
        ViewNavigator.remove(player);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        PlayerDataService.evict(AccountDomain.KEY, player.getUuid());
        player.remove();
    }

    private ViewSession<?> session() {
        return ViewNavigator.get(player).getCurrentSession();
    }

    private Material material(int slot) {
        return session().inventory().getItemStack(slot).material();
    }

    private void click(int slot, Click click) {
        session().onPreClickEvent(new InventoryPreClickEvent(session().inventory(), player, click));
    }

    private void start(HarpSong song) {
        player.openView(new HarpView(song));
        session().onOpenEvent(new InventoryOpenEvent(session().inventory(), player));
    }

    @Test
    void theMenuStartsOnlyUnlockedSongs() {
        player.openView(new MelodyView(), new MelodyView.State(null));
        assertEquals(Material.NOTE_BLOCK, material(10));
        assertEquals(Material.GRAY_DYE, material(11));
        click(11, new Click.Left(11));
        assertInstanceOf(MelodyView.class, session().view());
        click(10, new Click.Left(10));
        assertInstanceOf(HarpView.class, session().view());
    }

    @Test
    void aSongIsPlayedToItsEndAndLeadsBackToTheMenu() {
        HarpSong song = HarpSong.HYMN_TO_THE_JOY;
        start(song);
        assertEquals(Material.PINK_TERRACOTTA, material(BUTTON_ROW));
        menuPackets.set(0);

        int ticks = 0;
        while (session().view() instanceof HarpView) {
            assertTrue(ticks++ < 10_000);
            player.scheduler().processTick();
            if (!(session().view() instanceof HarpView)) break;
            for (int string = 0; string < HarpSong.STRINGS; string++) {
                int slot = BUTTON_ROW + string;
                if (material(slot) != Material.QUARTZ_BLOCK) continue;
                click(slot, new Click.Middle(slot));
                click(slot, new Click.Double(slot));
                if (session().view() instanceof HarpView) assertTrue(material(slot) != Material.QUARTZ_BLOCK);
            }
        }
        assertEquals(100, HarpSongs.getBest(player, song));
        assertInstanceOf(MelodyView.class, session().view());
        assertTrue(HarpSongs.isUnlocked(player, HarpSong.FRERE_JACQUES));
        // Every note enters the menu once and leaves each of its rows once
        assertTrue(menuPackets.get() < 30 * 2 * HarpGame.ROWS + 100, "packets: " + menuPackets.get());
    }

    @Test
    void leavingTheSongDoesNotCount() {
        start(HarpSong.HYMN_TO_THE_JOY);
        for (int tick = 0; tick < 100; tick++) player.scheduler().processTick();
        ViewNavigator.remove(player);
        for (int tick = 0; tick < 1_000; tick++) player.scheduler().processTick();
        assertEquals(-1, HarpSongs.getBest(player, HarpSong.HYMN_TO_THE_JOY));
    }
}
