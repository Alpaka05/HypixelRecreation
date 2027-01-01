package net.swofty.type.dwarvenmines.forge;

import java.util.stream.IntStream;
import net.minestom.server.MinecraftServer;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointForge;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.skilltree.HotmService;
import net.swofty.type.skyblockgeneric.skilltree.SkillTreeState;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ForgeTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");
    private static final long HOUR = 3_600_000;
    private static Instance instance;

    private TestPlayer player;
    private SkyBlockDataHandler handler;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadConfiguration() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
        for (String file : List.of("mining/dwarven.yml", "mining/forge.yml", "accessories/titanium.yml",
                "accessories/powder.yml")) {
            var items = YamlFileUtils.loadYaml(CONFIGURATION.resolve("items").resolve(file).toFile()).get("items");
            for (Map<String, Object> item : (List<Map<String, Object>>) items) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
        ForgeRecipes.load(CONFIGURATION.resolve("forge.yml").toFile());
        setCollections(new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.STONE;
            }

            @Override
            public Text getName() {
                return Text.literal("Mining");
            }

            @Override
            public ItemCollection[] getCollections() {
                return new ItemCollection[]{new ItemCollection(ItemType.HARD_STONE, new ItemCollectionReward(50),
                        new ItemCollectionReward(1000), new ItemCollectionReward(5000), new ItemCollectionReward(50_000)),
                        new ItemCollection(ItemType.MITHRIL, IntStream.of(50, 250, 1_000, 2_500, 5_000, 10_000, 250_000,
                                500_000, 1_000_000).mapToObj(ItemCollectionReward::new).toArray(ItemCollectionReward[]::new))};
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
        player = new TestPlayer();
        handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
        HotmService.data(player).addExperience(12_000);
    }

    @AfterEach
    void cleanup() {
        ViewNavigator.remove(player);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @ParameterizedTest
    @CsvSource({"1, 0, 0", "2, 0, 2", "3, 0, 3", "6, 0, 6", "6, 2, 7", "7, 0, 7", "7, 2, 7", "10, 10, 7"})
    void slotsUnlockWithTheHeartOfTheMountain(int tier, int core, int slots) {
        SkillTreeState tree = new SkillTreeState();
        tree.setLevel("core_of_the_mountain", core);

        assertEquals(slots, ForgeService.unlockedSlots(tier, tree));
    }

    @Test
    void lockedSlotsNameTheTierThatUnlocksThem() {
        assertEquals(2, ForgeService.requiredTier(0));
        assertEquals(2, ForgeService.requiredTier(1));
        assertEquals(3, ForgeService.requiredTier(2));
        assertEquals(7, ForgeService.requiredTier(6));
    }

    @ParameterizedTest
    @CsvSource({"0, false, 100", "1, false, 89.5", "19, false, 80.5", "20, false, 70", "0, true, 75", "20, true, 52.5"})
    void quickForgeAndMoltenForgeShortenTheDuration(int quickForge, boolean moltenForge, double percentage) {
        SkillTreeState tree = new SkillTreeState();
        tree.setLevel("quick_forge", quickForge);
        ForgeRecipe recipe = recipe(ItemType.POWDER_OF_ONE);

        assertEquals(HOUR * percentage / 100, ForgeService.durationMillis(recipe, tree, moltenForge), 1);
    }

    @Test
    void recipesAreListedByTheirRequirement() {
        List<Integer> tiers = ForgeRecipes.all().stream().map(ForgeRecipe::hotmTier).toList();

        assertEquals(tiers.stream().sorted().toList(), tiers);
        assertEquals(ForgeRecipes.all().size(), ForgeRecipes.all().stream().map(ForgeRecipe::item).distinct().count());
        for (ForgeRecipe recipe : ForgeRecipes.all()) {
            assertFalse(recipe.ingredients().isEmpty());
            assertTrue(recipe.duration().isPositive());
        }
    }

    @Test
    void aRecipeCanAlsoRequireACollection() {
        ForgeRecipe hotStuff = recipe(ItemType.HOT_STUFF);
        HotmService.data(player).addExperience(25_000);
        assertTrue(hotStuff.hasHotmTier(player));

        player.getCollection().set(ItemType.HARD_STONE, 49_999);
        assertFalse(hotStuff.isUnlockedBy(player));
        player.getCollection().set(ItemType.HARD_STONE, 50_000);
        assertTrue(hotStuff.isUnlockedBy(player));
    }

    @Test
    void startingTakesTheIngredientsFromInventoryAndSacks() {
        give(ItemType.REFINED_TITANIUM, 1);
        player.getSackItems().set(ItemType.REFINED_TITANIUM, 5);

        assertTrue(ForgeService.start(player, 0, recipe(ItemType.TITANIUM_TALISMAN)));

        assertEquals(0, player.getAmountInInventory(ItemType.REFINED_TITANIUM));
        assertEquals(4, player.getSackItems().getAmount(ItemType.REFINED_TITANIUM));
        assertEquals(ItemType.TITANIUM_TALISMAN, ForgeService.process(player, 0).item().getItemType());
    }

    @Test
    void nothingIsTakenWhenAnIngredientIsMissing() {
        give(ItemType.REFINED_TITANIUM, 6);

        assertFalse(ForgeService.start(player, 0, recipe(ItemType.TITANIUM_RING)));

        assertEquals(6, player.getAmountInInventory(ItemType.REFINED_TITANIUM));
        assertNull(ForgeService.process(player, 0));
    }

    @Test
    void nothingIsTakenForAnOccupiedOrLockedSlotOrALockedRecipe() {
        give(ItemType.REFINED_TITANIUM, 40);
        give(ItemType.TITANIUM_RING, 1);
        ForgeRecipe talisman = recipe(ItemType.TITANIUM_TALISMAN);

        assertTrue(ForgeService.start(player, 0, talisman));
        assertFalse(ForgeService.start(player, 0, talisman));
        assertFalse(ForgeService.start(player, 3, talisman));
        assertFalse(ForgeService.start(player, 1, recipe(ItemType.TITANIUM_ARTIFACT)));

        assertEquals(38, player.getAmountInInventory(ItemType.REFINED_TITANIUM));
        assertEquals(1, player.getAmountInInventory(ItemType.TITANIUM_RING));
    }

    @Test
    void anUpgradedAccessoryKeepsItsModifiers() {
        SkyBlockItem talisman = new SkyBlockItem(ItemType.TITANIUM_TALISMAN);
        talisman.getAttributeHandler().setRecombobulated(true);
        player.getInventory().addItemStack(talisman.getItemStack());
        give(ItemType.REFINED_TITANIUM, 6);

        assertTrue(ForgeService.start(player, 0, recipe(ItemType.TITANIUM_RING)));

        SkyBlockItem ring = ForgeService.process(player, 0).item();
        assertEquals(ItemType.TITANIUM_RING, ring.getItemType());
        assertTrue(ring.getAttributeHandler().isRecombobulated());
    }

    @Test
    void theItemIsHandedOutOnceAndOnlyWhenFinished() {
        give(ItemType.REFINED_TITANIUM, 2);
        ForgeService.start(player, 0, recipe(ItemType.TITANIUM_TALISMAN));

        assertFalse(ForgeService.claim(player, 0));
        finish(0);
        assertTrue(ForgeService.claim(player, 0));
        assertFalse(ForgeService.claim(player, 0));

        assertEquals(1, player.getAmountInInventory(ItemType.TITANIUM_TALISMAN));
    }

    @Test
    void theItemStaysInTheForgeWhileTheInventoryIsFull() {
        give(ItemType.REFINED_TITANIUM, 2);
        ForgeService.start(player, 0, recipe(ItemType.TITANIUM_TALISMAN));
        finish(0);
        for (int slot = 0; slot < 36; slot++) player.getInventory().setItemStack(slot, ItemStack.of(Material.DIRT, 64));

        assertFalse(ForgeService.claim(player, 0));
        assertNotNull(ForgeService.process(player, 0));
        assertEquals(0, player.getStash().getItemStashCount());

        player.getInventory().setItemStack(5, ItemStack.AIR);
        assertTrue(ForgeService.claim(player, 0));
        assertNull(ForgeService.process(player, 0));
    }

    @Test
    void processesSurviveChangingTheServer() {
        give(ItemType.REFINED_TITANIUM, 2);
        ForgeService.start(player, 1, recipe(ItemType.TITANIUM_TALISMAN));
        DatapointForge.Process started = ForgeService.process(player, 1);

        DatapointForge loaded = new DatapointForge("forge");
        loaded.deserializeValue(handler.get(SkyBlockDataHandler.Data.FORGE, DatapointForge.class).getSerializedValue());

        DatapointForge.Process process = loaded.getValue().processes().get(1);
        assertEquals(started.finishesAt(), process.finishesAt());
        assertEquals(ItemType.TITANIUM_TALISMAN, process.item().getItemType());
    }

    @Test
    void profilesDoNotShareTheirForge() {
        give(ItemType.REFINED_TITANIUM, 2);
        ForgeService.start(player, 0, recipe(ItemType.TITANIUM_TALISMAN));

        SkyBlockDataHandler other = SkyBlockDataHandler.initUserWithDefaultData(UUID.randomUUID(), UUID.randomUUID());

        assertTrue(other.get(SkyBlockDataHandler.Data.FORGE, DatapointForge.class).getValue().processes().isEmpty());
    }

    @Test
    void theMenusForgeAndHandOutAnItem() {
        give(ItemType.REFINED_TITANIUM, 4);
        player.openView(new GUIForge());

        click(10);
        assertInstanceOf(GUIForgeRecipes.class, ViewNavigator.get(player).getCurrentSession().view());
        List<ItemType> firstPage = ForgeRecipes.all().stream().map(ForgeRecipe::item).toList();
        int index = firstPage.indexOf(ItemType.TITANIUM_TALISMAN);
        click(10 + index / 7 * 9 + index % 7);
        assertInstanceOf(GUIForgeConfirm.class, ViewNavigator.get(player).getCurrentSession().view());
        var confirm = ViewNavigator.get(player).getCurrentSession();
        click(20);
        assertInstanceOf(GUIForge.class, ViewNavigator.get(player).getCurrentSession().view());

        confirm.onPreClickEvent(new InventoryPreClickEvent(confirm.inventory(), player, new Click.Left(20)));
        assertEquals(2, player.getAmountInInventory(ItemType.REFINED_TITANIUM));

        click(10);
        assertNotNull(ForgeService.process(player, 0));
        finish(0);
        click(10);
        assertEquals(1, player.getAmountInInventory(ItemType.TITANIUM_TALISMAN));
        assertNull(ForgeService.process(player, 0));
    }

    private void click(int slot) {
        var session = ViewNavigator.get(player).getCurrentSession();
        session.onPreClickEvent(new InventoryPreClickEvent(session.inventory(), player, new Click.Left(slot)));
    }

    private void finish(int slot) {
        Map<Integer, DatapointForge.Process> processes = handler
                .get(SkyBlockDataHandler.Data.FORGE, DatapointForge.class).getValue().processes();
        processes.computeIfPresent(slot, (_, process) -> new DatapointForge.Process(process.item(), 0));
    }

    private void give(ItemType item, int amount) {
        player.getInventory().addItemStack(new SkyBlockItem(item, amount).getItemStack());
    }

    private static ForgeRecipe recipe(ItemType item) {
        return ForgeRecipes.all().stream().filter(recipe -> recipe.item() == item).findFirst().orElseThrow();
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "ForgeTest"), new PlayerConnection() {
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
    }
}
