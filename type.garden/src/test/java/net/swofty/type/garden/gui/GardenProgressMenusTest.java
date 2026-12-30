package net.swofty.type.garden.gui;

import net.minestom.server.MinecraftServer;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.garden.GardenServices;
import net.swofty.type.garden.config.GardenConfigRegistry;
import net.swofty.type.garden.greenhouse.GreenhouseCrop;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.View;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.garden.GardenData;
import net.swofty.type.skyblockgeneric.garden.WateringCanTank;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GardenProgressMenusTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private SkyBlockPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws Exception {
        if (MinecraftServer.process() == null) MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("farming/mutations.yml", "farming/garden_farming.yml", "farming/garden024.yml", "accessories/bioanalysis.yml")) {
            for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(CONFIGURATION.resolve("items").resolve(file).toFile()).get("items")) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
        GardenConfigRegistry.reload(CONFIGURATION.resolve("garden"));
        GardenServices.greenhouse().reload();
        GardenServices.composter().reload();
        GardenServices.visitors().reload();
        GardenServices.levels().reload();
        setCollections(new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.STONE;
            }

            @Override
            public Text getName() {
                return Text.literal("Farming");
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
    void join() {
        player = new SkyBlockPlayer(new GameProfile(UUID.randomUUID(), "GardenTest"), new PlayerConnection() {
            @Override
            public void sendPacket(SendablePacket packet) {
            }

            @Override
            public SocketAddress getRemoteAddress() {
                return new InetSocketAddress(0);
            }
        });
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void leave() {
        ViewNavigator.remove(player);
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    private void click(View<DefaultState> menu, int slot) {
        ViewSession<DefaultState> session = ViewNavigator.get(player).replace(menu, new DefaultState());
        ViewLayout<DefaultState> layout = new ViewLayout<>(menu.configuration().getInventoryType());
        menu.layout(layout, session.state(), session.context());
        layout.components().get(slot).onClick().accept(new ClickContext<>(slot, new Click.Left(slot), player, session.state()), session.context());
    }

    @Test
    void theFirstAnalysisPaysMoreAndReachesTheFirstMilestone() {
        GreenhouseCrop dustgrain = GardenServices.greenhouse().getCrop("DUSTGRAIN");
        int slot = GardenServices.greenhouse().getMutations().indexOf(dustgrain);
        player.setCoins(25_000);
        click(new GUICropAnalyzer(), slot);
        assertEquals(0, GardenGuiSupport.core(player).getCopper(), "Nothing happens without the mutation");

        player.getSackItems().increase(ItemType.DUSTGRAIN, 3);
        click(new GUICropAnalyzer(), slot);
        assertEquals(255, GardenGuiSupport.core(player).getCopper());
        assertEquals(1, GardenGuiSupport.greenhouse(player).getDnaMilestone());
        click(new GUICropAnalyzer(), slot);
        assertEquals(260, GardenGuiSupport.core(player).getCopper());
        click(new GUICropAnalyzer(), slot);
        assertEquals(260, GardenGuiSupport.core(player).getCopper(), "The coins only last for two analyses");
        assertEquals(1, player.getSackItems().getAmount(ItemType.DUSTGRAIN));
    }

    @Test
    void composterUpgradesNeedTheGardenLevelTheCopperAndTheItems() {
        GardenData.GardenCoreData core = GardenGuiSupport.core(player);
        core.setCopper(100);
        player.getSackItems().increase(ItemType.ENCHANTED_WHEAT, 128);
        click(new GUIComposterUpgrades(), 11);
        assertTrue(GardenGuiSupport.composter(player).getUpgrades().isEmpty());

        core.setLevel(2);
        click(new GUIComposterUpgrades(), 11);
        assertEquals(1, GardenGuiSupport.composter(player).getUpgrades().get("speed"));
        assertEquals(0, core.getCopper());
        assertEquals(0, player.getSackItems().getAmount(ItemType.ENCHANTED_WHEAT));
    }

    @Test
    void gardenExperienceRaisesTheLevel() {
        GardenServices.levels().addExperience(player, 69);
        assertEquals(1, GardenGuiSupport.core(player).getLevel());
        GardenServices.levels().addExperience(player, 451);
        assertEquals(5, GardenGuiSupport.core(player).getLevel());
    }

    @Test
    void wateringCansRememberTheirWater() {
        SkyBlockItem can = new SkyBlockItem(ItemType.HYDRO_CAN_1000);
        assertEquals(0, WateringCanTank.water(can));
        WateringCanTank.setWater(can, 2_500);
        assertEquals(2_500, WateringCanTank.water(new SkyBlockItem(can.getItemStack())));
        assertEquals(List.of("<7>Water: <b>2,500<7>/3k"), WateringCanTank.lore(can));
    }
}
