package net.swofty.type.skyblockgeneric.gui.hex;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.coordinate.Vec;
import net.minestom.server.entity.damage.Damage;
import net.minestom.server.entity.damage.DamageType;
import net.minestom.server.event.inventory.InventoryPreClickEvent;
import net.minestom.server.instance.Instance;
import net.minestom.server.inventory.AbstractInventory;
import net.minestom.server.inventory.Inventory;
import net.minestom.server.inventory.InventoryType;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.item.reforge.Reforge;
import net.swofty.commons.skyblock.item.reforge.ReforgeLoader;
import net.swofty.commons.skyblock.item.reforge.ReforgeType;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.inventory.ItemStacks;
import net.swofty.type.generic.gui.v2.DefaultState;
import net.swofty.type.generic.gui.v2.StatelessView;
import net.swofty.type.generic.gui.v2.ViewConfiguration;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ViewContext;
import net.swofty.type.skyblockgeneric.bazaar.BazaarConnector;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointBackpacks;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCompletedBazaarTransactions.CompletedBazaarTransaction;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointSkills;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointStorage;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.gui.inventories.hex.GUIHex;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.item.upgrade.Essence;
import net.swofty.type.skyblockgeneric.skill.SkillCategories;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.user.statistics.PlayerStatistics;
import net.swofty.type.skyblockgeneric.utility.groups.EnchantItemGroups;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class GUIHexTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private static final int ITEM_SLOT = 22;
    private static final ItemType TRADED_STONE = ItemType.ENCHANTED_BONE;
    private static Instance instance;

    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        instance.loadChunk(0, 0).join();
        for (String file : List.of("enchantment.yml", "experimentation.yml", "darkauction.yml", "crimson.yml", "armor/crimson.yml",
                "mining/fine.yml", "mining/perfect.yml", "backpacks.yml", "vanilla/items/others.yml")) {
            for (Map<String, Object> item : items(file)) ItemConfigParser.parseItem(item);
        }

        setCollections(new CollectionCategory() {
            @Override
            public Material getDisplayIcon() {
                return Material.STONE;
            }

            @Override
            public Text getName() {
                return Text.literal("Test");
            }

            @Override
            public CollectionCategory.ItemCollection[] getCollections() {
                return new CollectionCategory.ItemCollection[0];
            }
        });

        var reforges = ReforgeLoader.class.getDeclaredField("LOADED_REFORGES");
        reforges.setAccessible(true);
        ((Map<String, Reforge>) reforges.get(null)).put("hextest", new Reforge("hextest", "Hextest", "Hextest",
                Set.of(ReforgeType.SWORDS, ReforgeType.ARMOR), (statistics, _) -> statistics));
        ItemConfigParser.parseItem(Map.of("id", TRADED_STONE.name(), "material", "bone", "name", "Test Stone", "rarity", "UNCOMMON",
                "components", List.of(Map.of("id", "REFORGE_STONE", "reforge", "hextest", "legendary_cost", 1000))));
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

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(String file) throws IOException {
        return (List<Map<String, Object>>) YamlFileUtils.loadYaml(ITEMS.resolve(file).toFile()).get("items");
    }

    @BeforeEach
    void openTheHex() {
        player = new TestPlayer();
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
        player.setCoins(0);
        player.openView(new GUIHex());
    }

    @AfterEach
    void cleanup() {
        ViewNavigator.remove(player);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    // ---- the item is never lost or duplicated

    @Test
    void closingReturnsTheItemOnce() {
        placeSword();
        assertEquals(0, swords());

        ViewSession<?> session = session();
        session.close(ViewSession.CloseReason.PLAYER_EXITED);
        session.close(ViewSession.CloseReason.PLAYER_EXITED);

        assertEquals(1, swords());
    }

    @Test
    void closingInASubMenuReturnsTheItemOnce() {
        placeSword();
        click("Books");
        assertEquals("The Hex ➜ Books", title());

        player.closeInventory();
        player.releaseMenuItems();

        assertEquals(1, swords());
    }

    @Test
    void disconnectingReturnsTheItemOnce() {
        placeSword();
        click("Enchantments");

        player.releaseMenuItems();
        player.releaseMenuItems();

        assertEquals(1, swords());
    }

    @Test
    void theItemSurvivesDyingWithTheMenuOpen() {
        HypixelTypeLoader original = HypixelConst.getTypeLoader();
        var loaderValues = new HypixelTypeLoader.LoaderValues(_ -> Pos.ZERO, false);
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class}, (_, method, _) -> switch (method.getName()) {
                    case "getType" -> ServerType.SKYBLOCK_HUB;
                    case "getLoaderValues" -> loaderValues;
                    default -> null;
                }));
        try {
            placeSword();
            player.die();
            player.releaseMenuItems();
            assertEquals(1, swords());
        } finally {
            HypixelConst.setTypeLoader(original);
        }
    }

    @Test
    void anotherMenuReturnsTheItemOnce() {
        placeSword();

        player.openView(new EmptyView());
        assertEquals(1, swords());
        ViewNavigator.get(player).pop();
        player.releaseMenuItems();

        assertEquals(1, swords());
    }

    @Test
    void aFullInventoryStashesTheItemWithEverythingOnIt() {
        SkyBlockItem gem = new SkyBlockItem(ItemType.PERFECT_RUBY_GEM);
        gem.getAttributeHandler().setRecombobulated(true);
        player.getInventory().setCursorItem(gem.getItemStack());
        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));
        for (int i = 0; i < 36; i++) player.getInventory().setItemStack(i, ItemStack.of(Material.DIAMOND_PICKAXE));

        player.releaseMenuItems();

        assertTrue(player.getStash().getMaterialStash().isEmpty());
        assertEquals(1, player.getStash().getItemStash().size());
        assertTrue(player.getStash().getItemStash().getFirst().getAttributeHandler().isRecombobulated());
    }

    @Test
    void unmodifiedMaterialsStillGoToTheMaterialStash() {
        player.addToStash(new SkyBlockItem(ItemType.FINE_JASPER_GEM, 20));

        assertEquals(20, player.getStash().getMaterialStash().get(ItemType.FINE_JASPER_GEM));
    }

    @Test
    void doubleClickingTheItemSlotKeepsOneItem() {
        placeSword();
        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));
        click(ITEM_SLOT, new Click.Double(ITEM_SLOT));
        assertEquals(1, swords());
        assertFalse(player.getInventory().getCursorItem().isAir());

        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));
        click(ITEM_SLOT, new Click.Double(ITEM_SLOT));
        assertEquals(0, swords());

        player.releaseMenuItems();
        assertEquals(1, swords());
    }

    @Test
    void shiftClicksMoveTheItemInAndOut() {
        player.getInventory().setItemStack(3, new SkyBlockItem(ItemType.MIDAS_SWORD).getItemStack());
        player.getInventory().setItemStack(4, new SkyBlockItem(ItemType.MIDAS_SWORD).getItemStack());

        assertTrue(clickBottom(new Click.LeftShift(3)));
        assertTrue(clickBottom(new Click.LeftShift(4)));
        assertEquals(1, swords());
        click(ITEM_SLOT, new Click.LeftShift(ITEM_SLOT));

        assertEquals(2, swords());
        player.releaseMenuItems();
        assertEquals(2, swords());
    }

    @Test
    void swappingWithTheCursorExchangesTheItems() {
        placeSword();
        player.getInventory().setCursorItem(new SkyBlockItem(ItemType.CRIMSON_HELMET).getItemStack());

        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));

        assertEquals(ItemType.MIDAS_SWORD, new SkyBlockItem(player.getInventory().getCursorItem()).getItemType());
        assertEquals(ItemType.CRIMSON_HELMET, shown().getItemType());
    }

    @Test
    void theShownItemsCannotBeTaken() {
        placeSword();
        click("Books");
        for (Click click : List.of(new Click.Left(19), new Click.LeftShift(19), new Click.HotbarSwap(0, 19), new Click.Double(19))) {
            assertTrue(click(19, click));
        }
        assertEquals(0, swords());
        assertTrue(player.getInventory().getCursorItem().isAir());
    }

    @Test
    void stacksAreRefusedAndReturnedWhole() {
        player.getInventory().setCursorItem(new SkyBlockItem(ItemType.PERFECT_RUBY_GEM, 5).getItemStack());
        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));

        assertEquals("The Hex is displeased!", name(12));
        player.releaseMenuItems();
        assertEquals(5, player.countItem(ItemType.PERFECT_RUBY_GEM));
    }

    // ---- upgrades

    @Test
    void potatoBooksAreTakenFromEveryInventoryUpToTheirLimit() {
        player.getInventory().setItemStack(0, new SkyBlockItem(ItemType.HOT_POTATO_BOOK, 3).getItemStack());
        player.getSackItems().set(ItemType.HOT_POTATO_BOOK, 4);
        DatapointStorage.PlayerStorage storage = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.STORAGE, DatapointStorage.class).getValue();
        storage.addPage(1);
        storage.getPage(1).items[7] = new SkyBlockItem(ItemType.HOT_POTATO_BOOK, 2);
        SkyBlockItem backpack = new SkyBlockItem(ItemType.SMALL_BACKPACK);
        backpack.getAttributeHandler().getBackpackData().items().add(new SkyBlockItem(ItemType.HOT_POTATO_BOOK, 2).toUnderstandable());
        var backpacks = player.getSkyblockDataHandler()
                .get(SkyBlockDataHandler.Data.BACKPACKS, DatapointBackpacks.class).getValue().getBackpacks();
        backpacks.put(1, backpack.toUnderstandable());

        placeSword();
        click("Books");
        for (int i = 0; i < 14; i++) click("Hot Potato Book");

        assertEquals(10, shown().getAttributeHandler().getHotPotatoBookData().getAmount(ItemType.HOT_POTATO_BOOK));
        int left = player.countItem(ItemType.HOT_POTATO_BOOK) + player.getSackItems().getAmount(ItemType.HOT_POTATO_BOOK)
                + Stream.of(storage.getPage(1).items).filter(item -> item != null).mapToInt(SkyBlockItem::getAmount).sum()
                + new SkyBlockItem(backpacks.get(1)).getAttributeHandler().getBackpackData().items().stream()
                .filter(item -> item.itemKey() == ItemType.HOT_POTATO_BOOK).mapToInt(item -> item.amount()).sum();
        assertEquals(1, left);
    }

    @Test
    void fumingPotatoBooksGoBeyondTheLimit() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.MIDAS_SWORD);
        sword.getAttributeHandler().getHotPotatoBookData().setPotatoType(PotatoType.WEAPONS);
        sword.getAttributeHandler().getHotPotatoBookData().addAmount(ItemType.HOT_POTATO_BOOK, 10);
        player.getInventory().setItemStack(0, new SkyBlockItem(ItemType.FUMING_POTATO_BOOK, 6).getItemStack());
        place(sword);
        click("Books");

        for (int i = 0; i < 6; i++) click("Fuming Potato Book");

        assertEquals(15, shown().getAttributeHandler().getHotPotatoBookData().getTotalAmount());
        assertEquals(1, player.countItem(ItemType.FUMING_POTATO_BOOK));
    }

    @Test
    void withoutTheBookNothingHappens() {
        placeSword();
        click("Books");
        click("Hot Potato Book");

        assertEquals(0, shown().getAttributeHandler().getHotPotatoBookData().getTotalAmount());
    }

    @Test
    void tableEnchantmentsCostLevelsAndCanBeRemoved() {
        player.setExperience(50_000);
        int levels = player.getLevel();
        placeSword();
        click("Enchantments");
        click("Sharpness");
        click("Sharpness V");
        assertEquals(5, enchantment(EnchantmentType.SHARPNESS));
        int cost = levels - player.getLevel();
        assertTrue(cost > 0);

        player.addExperience(1);
        assertEquals(levels - cost, player.getLevel());

        click("Sharpness V");
        assertEquals(0, enchantment(EnchantmentType.SHARPNESS));
    }

    @Test
    void conflictingEnchantmentsReplaceEachOther() {
        player.setExperience(5000);
        SkyBlockItem sword = new SkyBlockItem(ItemType.MIDAS_SWORD);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.PROSECUTE, 1));
        place(sword);
        click("Enchantments");
        clickAcrossPages("Execute");
        click("Execute I");

        assertEquals(1, enchantment(EnchantmentType.EXECUTE));
        assertEquals(0, enchantment(EnchantmentType.PROSECUTE));
    }

    @Test
    void levelsBeyondTheTableNeedTheMatchingBook() {
        player.setExperience(200_000);
        SkyBlockItem wrongBook = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        wrongBook.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SMITE, 5));
        SkyBlockItem book = new SkyBlockItem(ItemType.ENCHANTED_BOOK);
        book.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SMITE, 6));
        player.getInventory().setItemStack(0, wrongBook.getItemStack());
        placeSword();
        click("Enchantments");
        clickAcrossPages("Smite");
        click("Smite VI");
        assertEquals(0, enchantment(EnchantmentType.SMITE));

        player.getInventory().setItemStack(1, book.getItemStack());
        click("Smite VI");

        assertEquals(6, enchantment(EnchantmentType.SMITE));
        assertTrue(player.getInventory().getItemStack(1).isAir());
        assertEquals(1, player.countItem(ItemType.ENCHANTED_BOOK));
    }

    @Test
    void anvilUpgradesAreListedOnceTheyFit() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.MIDAS_SWORD);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SMITE, 6));
        player.getInventory().setItemStack(0, new SkyBlockItem(ItemType.SEVERED_HAND).getItemStack());
        place(sword);
        click("Modifiers");
        click("Severed Hand");

        assertEquals(7, enchantment(EnchantmentType.SMITE));
        assertEquals(0, player.countItem(ItemType.SEVERED_HAND));
    }

    @Test
    void reforgeStonesCostCoinsAndTheStone() {
        player.setCoins(1500);
        player.getInventory().setItemStack(0, new SkyBlockItem(TRADED_STONE, 2).getItemStack());
        placeSword();
        click("Reforges");
        click("Test Stone");
        click("Test Stone");

        assertEquals("hextest", shown().getAttributeHandler().getReforge().getId());
        assertEquals(500, player.getCoins());
        assertEquals(1, player.countItem(TRADED_STONE));
    }

    @Test
    void randomReforgesCostCoins() {
        player.setCoins(6000);
        placeSword();
        click("Reforges");
        click("Random Basic Reforge");
        click("Random Basic Reforge");

        assertNotNull(shown().getAttributeHandler().getReforge());
        assertEquals(1000, player.getCoins());
    }

    @Test
    void starsCostEssence() {
        Essence.CRIMSON.add(player, 30);
        place(new SkyBlockItem(ItemType.CRIMSON_HELMET));
        click("Item Upgrades");
        click("Upgrade Item");
        click("Upgrade Item");

        assertEquals(1, shown().getAttributeHandler().getUpgradeLevel());
        assertEquals(0, Essence.CRIMSON.get(player));
    }

    @Test
    void gemstoneSlotsAreUnlockedAndFilled() {
        player.setCoins(60_000);
        player.getInventory().setItemStack(0, new SkyBlockItem(ItemType.FINE_JASPER_GEM, 20).getItemStack());
        player.getInventory().setItemStack(1, new SkyBlockItem(ItemType.PERFECT_JASPER_GEM, 2).getItemStack());
        placeSword();
        click("Gemstones");
        click(22, new Click.Left(22));
        assertTrue(shown().getAttributeHandler().getGemData().isSlotUnlocked(0));
        assertEquals(10_000, player.getCoins());
        assertEquals(0, player.countItem(ItemType.FINE_JASPER_GEM));

        click(22, new Click.Left(22));
        click("Perfect Jasper Gemstone");
        click(22, new Click.Left(22));

        assertEquals(ItemType.PERFECT_JASPER_GEM, shown().getAttributeHandler().getGemData().getGem(0).filledWith);
        assertEquals(1, player.countItem(ItemType.PERFECT_JASPER_GEM));
        player.releaseMenuItems();
        assertEquals(1, swords());
    }

    @Test
    void bottlesAreConsumedRightAway() {
        player.enchanting = 0;
        player.getInventory().setItemStack(0, new SkyBlockItem(ItemType.GRAND_EXP_BOTTLE).getItemStack());
        placeSword();
        click("Enchantments");
        click("Experience Bottles");
        click("Grand Experience Bottle");

        assertEquals(1500, player.getExperience());
        assertEquals(0, player.countItem(ItemType.GRAND_EXP_BOTTLE));
        assertEquals("Bottles of Enchanting", title());
    }

    @Test
    void enchantmentsNeedTheirEnchantingLevel() {
        player.enchanting = 0;
        placeSword();
        click("Enchantments");
        EnchantmentType locked = Arrays.stream(EnchantmentType.values())
                .filter(type -> type.getEnch().getRequiredEnchantingLevel() > 0
                        && type.getEnch().getGroups().contains(EnchantItemGroups.SWORD)).findFirst().orElseThrow();
        clickAcrossPages(locked.getName());

        assertEquals("Enchant Item", name(28));
        assertTrue(IntStream.range(0, 54).anyMatch(i -> name(i).equals(locked.getName())));
    }

    @Test
    void booksAndModifiersNeedCarpentry() {
        player.carpentry = 19;
        placeSword();
        click("Books");

        assertEquals("The Hex", title());
    }

    // ---- Bazaar

    @Test
    void missingItemsAreBoughtAndUsedAtOnce() {
        player.setCoins(2000);
        player.offers = 1;
        placeSword();
        click("Reforges");
        tick();
        click("Test Stone");
        click("Test Stone");
        assertNull(shown().getAttributeHandler().getReforge());

        player.deliver();
        for (int i = 0; i < 10; i++) tick();

        assertEquals("hextest", shown().getAttributeHandler().getReforge().getId());
        assertEquals(1, player.orders);
        assertEquals(0, player.countItem(TRADED_STONE));
        assertEquals(2000 - 1000 - 100, player.getCoins(), 0.001);
        assertTrue(transactions().getUnclaimedTransactions().isEmpty());
    }

    @Test
    void closingDuringAPurchaseUpgradesTheReturnedItem() {
        player.setCoins(2000);
        player.offers = 1;
        placeSword();
        click("Reforges");
        tick();
        click("Test Stone");
        player.closeInventory();
        player.releaseMenuItems();
        assertEquals(1, swords());

        player.deliver();
        for (int i = 0; i < 10; i++) tick();

        assertEquals(1, swords());
        SkyBlockItem sword = Arrays.stream(player.getAllInventoryItems())
                .filter(item -> item.getItemType() == ItemType.MIDAS_SWORD).findFirst().orElseThrow();
        assertEquals("hextest", sword.getAttributeHandler().getReforge().getId());
        assertEquals(0, player.countItem(TRADED_STONE));
    }

    @Test
    void purchasesForAnItemThatIsGoneAreHandedOver() {
        player.setCoins(2000);
        player.offers = 1;
        placeSword();
        click("Reforges");
        tick();
        click("Test Stone");
        player.closeInventory();
        player.releaseMenuItems();
        player.getInventory().clear();

        player.deliver();
        for (int i = 0; i < 10; i++) tick();

        assertEquals(1, player.countItem(TRADED_STONE));
        assertEquals(0, swords());
    }

    @Test
    void undeliveredPurchasesStayClaimable() {
        player.setCoins(2000);
        player.offers = 1;
        placeSword();
        click("Reforges");
        tick();
        click("Test Stone");
        for (int i = 0; i < 300; i++) tick();
        player.deliver();

        assertNull(shown().getAttributeHandler().getReforge());
        assertEquals(1, transactions().getUnclaimedCount());
    }

    @Test
    void withoutSupplyNothingIsBought() {
        player.setCoins(2000);
        placeSword();
        click("Reforges");
        tick();
        click("Test Stone");

        assertEquals(0, player.orders);
        assertEquals(2000, player.getCoins());
    }

    // ---- helpers

    private void placeSword() {
        place(new SkyBlockItem(ItemType.MIDAS_SWORD));
    }

    private void place(SkyBlockItem item) {
        player.getInventory().setCursorItem(item.getItemStack());
        click(ITEM_SLOT, new Click.Left(ITEM_SLOT));
        assertTrue(player.getInventory().getCursorItem().isAir());
    }

    private ViewSession<?> session() {
        return ViewNavigator.get(player).getCurrentSession();
    }

    private Inventory view() {
        return session().inventory();
    }

    private String title() {
        return Text.component(view().getTitle()).plain();
    }

    private String name(int slot) {
        return ItemStacks.nameText(view().getItemStack(slot)).plain();
    }

    /** The upgraded item, which sub menus show in another slot than the main menu. */
    private SkyBlockItem shown() {
        return new SkyBlockItem(view().getItemStack(title().equals("The Hex") ? ITEM_SLOT : 19));
    }

    private int enchantment(EnchantmentType type) {
        SkyBlockEnchantment enchantment = shown().getAttributeHandler().getEnchantment(type);
        return enchantment == null ? 0 : enchantment.level();
    }

    private void click(String name) {
        int slot = IntStream.range(0, 54).filter(i -> i != 19 && i != 28 && name(i).equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError(name + " not in " + IntStream.range(0, 54).mapToObj(this::name).distinct().toList()));
        click(slot, new Click.Left(slot));
    }

    private void clickAcrossPages(String name) {
        while (IntStream.range(0, 54).noneMatch(i -> name(i).equals(name))) click("Next Page");
        click(name);
    }

    private boolean click(int slot, Click click) {
        return send(view(), click);
    }

    private boolean clickBottom(Click click) {
        return send(player.getInventory(), click);
    }

    private boolean send(AbstractInventory inventory, Click click) {
        InventoryPreClickEvent event = new InventoryPreClickEvent(inventory, player, click);
        session().onPreClickEvent(event);
        return event.isCancelled();
    }

    private void tick() {
        player.scheduler().processTick();
        player.scheduler().processTickEnd();
    }

    private DatapointCompletedBazaarTransactions.PlayerCompletedBazaarTransactions transactions() {
        return player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.COMPLETED_BAZAAR_TRANSACTIONS,
                DatapointCompletedBazaarTransactions.class).getValue();
    }

    /** Swords the player owns outside The Hex. */
    private int swords() {
        int carried = player.countItem(ItemType.MIDAS_SWORD);
        int stashed = (int) player.getStash().getItemStash().stream().filter(item -> item.getItemType() == ItemType.MIDAS_SWORD).count();
        return carried + stashed + (new SkyBlockItem(player.getInventory().getCursorItem()).getItemType() == ItemType.MIDAS_SWORD ? 1 : 0);
    }

    private static final class EmptyView extends StatelessView {
        @Override
        public ViewConfiguration<DefaultState> configuration() {
            return new ViewConfiguration<>("Empty", InventoryType.CHEST_1_ROW);
        }

        @Override
        public void layout(ViewLayout<DefaultState> layout, DefaultState state, ViewContext ctx) {
        }
    }

    private final class TestPlayer extends SkyBlockPlayer {
        private int carpentry = 50;
        private int enchanting = 60;
        private int offers;
        private int orders;
        private double orderPrice;

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "HexTest"), new PlayerConnection() {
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

        private void die() {
            lastDamage = new Damage(DamageType.FALL, null, null, null, 1);
            kill();
        }

        @Override
        public CompletableFuture<Void> teleport(Pos position, Vec velocity, long[] chunks, int flags, boolean shouldConfirm) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public PlayerStatistics getStatistics() {
            return new PlayerStatistics(this) {
                @Override
                public ItemStatistics allStatistics() {
                    return ItemStatistic.getOfAllBaseValues();
                }
            };
        }

        @Override
        public boolean isIronman() {
            return false;
        }

        @Override
        public DatapointSkills.PlayerSkills getSkills() {
            return new DatapointSkills.PlayerSkills(new HashMap<>(), ItemStatistics.empty()) {
                @Override
                public Integer getCurrentLevel(SkillCategories category) {
                    return switch (category) {
                        case CARPENTRY -> carpentry;
                        case ENCHANTING -> enchanting;
                        default -> 0;
                    };
                }

                @Override
                public void increase(SkyBlockPlayer player, SkillCategories category, Double value) {
                }
            };
        }

        /** What the Bazaar service reports back once the order was matched: bought for 100 instead of the 104 paid. */
        private void deliver() {
            transactions().addTransaction(CompletedBazaarTransaction.createBuyTransaction(
                    TRADED_STONE.name(), 1, orderPrice / 1.04, orderPrice, UUID.randomUUID()));
        }

        @Override
        public BazaarConnector getBazaarConnector() {
            return new BazaarConnector(this) {
                @Override
                public boolean isTraded(ItemType itemType) {
                    return itemType == TRADED_STONE;
                }

                @Override
                public CompletableFuture<BazaarItemData> getItemData(ItemType itemType) {
                    return CompletableFuture.completedFuture(new BazaarItemData(itemType.name(), List.of(), offers == 0 ? List.of()
                            : List.of(new MarketOrder(UUID.randomUUID(), UUID.randomUUID(), 100, offers))));
                }

                @Override
                public CompletableFuture<BazaarResult> createBuyOrder(ItemType itemType, double pricePerUnit, int quantity) {
                    orders++;
                    orderPrice = pricePerUnit;
                    return CompletableFuture.completedFuture(new BazaarResult(true, ""));
                }

                @Override
                public CompletableFuture<Boolean> isOnline() {
                    return CompletableFuture.completedFuture(false);
                }
            };
        }
    }
}
