package net.swofty.type.hub.gui.elizabeth;

import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.StringUtility;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.HypixelDataHandler;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.data.domain.AccountDomain;
import net.swofty.type.generic.gui.inventory.HypixelInventoryGUI;
import net.swofty.type.hub.gui.elizabeth.subguis.GUICityProject;
import net.swofty.type.hub.gui.elizabeth.subguis.GUIPreviousCityProjects;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrade;
import net.swofty.type.skyblockgeneric.community.CommunityUpgrades;
import net.swofty.type.skyblockgeneric.community.project.CityProject;
import net.swofty.type.skyblockgeneric.community.project.CityProjectRegistry;
import net.swofty.type.skyblockgeneric.community.project.CityProjectTestRegistry;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommunityShopTabsTest {
    private SkyBlockPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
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
        try (Stream<Path> files = Files.list(Path.of("../configuration/skyblock/items/communitycenter"))) {
            for (Path file : files.toList()) {
                for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file.toFile()).get("items")) {
                    ItemConfigParser.parseItem(item);
                }
            }
        }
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
        player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "ShopTest"), new PlayerConnection() {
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
        HypixelDataHandler account = HypixelDataHandler.initUserWithDefaultData(player.getUuid());
        for (HypixelDataHandler.Data data : HypixelDataHandler.Data.values()) account.get(data).setUser(null);
        PlayerDataService.store(AccountDomain.KEY, player.getUuid(), account);
    }

    @AfterEach
    void removePlayer() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        PlayerDataService.evict(AccountDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void everyTabRendersAndMarksItself() {
        Map<Integer, GUICommunityShop> tabs = Map.of(10, new GUICityProjects(), 11, new GUIAccountAndProfileUpgrades(),
                12, new GUIBuyBoosterCookies(), 13, new GUIBitsShop(), 14, new GUIFIRESales(), 16, new GUIHypixelRanks());
        tabs.forEach((divider, gui) -> {
            render(gui);
            for (int slot : tabs.keySet()) {
                assertEquals(slot == divider ? Material.LIME_STAINED_GLASS_PANE : Material.GRAY_STAINED_GLASS_PANE,
                        stack(gui, slot).material());
                assertEquals(slot == divider, lore(gui, slot - 9).contains("Currently selected!"));
            }
        });
    }

    @Test
    void theUpgradeLoreFollowsItsState() {
        long now = System.currentTimeMillis();
        assertTrue(upgradeLore(30).contains("Click to start upgrade!"));
        assertTrue(upgradeLore(24).contains("Cannot afford this!"));

        CommunityUpgrades.start(player, CommunityUpgrade.ENDER_CHEST_PAGES, now);
        assertTrue(upgradeLore(30).contains("Currently upgrading!"));
        assertTrue(upgradeLore(33).contains("You already have an upgrade underway!"));
        assertTrue(upgradeLore(2).contains("Account: Ender Chest Pages I"));

        CommunityUpgrades.claim(player, CommunityUpgrade.ENDER_CHEST_PAGES, now + 6 * 86_400_000L);
        assertTrue(upgradeLore(30).contains("Current: 2 pages"));
        CommunityUpgrades.start(player, CommunityUpgrade.MAGIC_FIND, 0);
        assertTrue(upgradeLore(33).contains("Click to claim!"));
    }

    @Test
    void theCurrentProjectIsShownUntilItIsReleased() throws Exception {
        CityProjectTestRegistry.load();
        try {
            CityProject project = CityProjectRegistry.getProjects().getFirst();
            GUICityProjects tab = new GUICityProjects();
            render(tab);
            assertTrue(lore(tab, 31).contains("Contributions: 0/500,000"));
            assertTrue(lore(tab, 50).contains("completed 0 projects"));

            GUICityProject menu = new GUICityProject(project);
            render(menu);
            assertEquals("City Project", lore(menu, 4).lines().findFirst().orElseThrow());
            for (int slot : new int[]{28, 30, 32, 34}) assertTrue(lore(menu, slot).endsWith("Cannot afford this!"));
            assertTrue(lore(menu, 28).contains("earn 200 Fame"));
            assertTrue(lore(menu, 28).contains("x512"));
            assertTrue(lore(menu, 34).contains("100 Bits"));

            CityProjectTestRegistry.release(project);
            GUICityProjects next = new GUICityProjects();
            render(next);
            assertEquals(Material.ANVIL, stack(next, 31).material());
            assertTrue(lore(next, 50).contains("completed 1 project\n"));
            GUIPreviousCityProjects previous = new GUIPreviousCityProjects();
            render(previous);
            assertEquals(Material.BRICKS, stack(previous, 10).material());
            assertTrue(stack(previous, 11).isAir());
        } finally {
            CityProjectTestRegistry.unload();
        }
    }

    private String upgradeLore(int slot) {
        GUIAccountAndProfileUpgrades gui = new GUIAccountAndProfileUpgrades();
        render(gui);
        return lore(gui, slot);
    }

    private void render(HypixelInventoryGUI gui) {
        gui.open(player);
        long deadline = System.currentTimeMillis() + 10_000;
        while (!gui.isHasFinishedLoading() && System.currentTimeMillis() < deadline) Thread.onSpinWait();
        assertTrue(gui.isHasFinishedLoading(), () -> gui.getClass().getSimpleName() + " did not open");
    }

    private static ItemStack stack(HypixelInventoryGUI gui, int slot) {
        return gui.getInventory().getItemStack(slot);
    }

    private static String lore(HypixelInventoryGUI gui, int slot) {
        return stack(gui, slot).get(DataComponents.LORE).stream()
                .map(StringUtility::getTextFromComponent).collect(Collectors.joining("\n"));
    }
}
