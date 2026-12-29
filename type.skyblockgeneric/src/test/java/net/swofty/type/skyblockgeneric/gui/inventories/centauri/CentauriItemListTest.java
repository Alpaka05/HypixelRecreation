package net.swofty.type.skyblockgeneric.gui.inventories.centauri;

import net.minestom.server.MinecraftServer;
import net.minestom.server.component.DataComponents;
import net.minestom.server.instance.Instance;
import net.minestom.server.inventory.click.Click;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.text.Text;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.generic.gui.v2.ViewLayout;
import net.swofty.type.generic.gui.v2.ViewNavigator;
import net.swofty.type.generic.gui.v2.ViewSession;
import net.swofty.type.generic.gui.v2.context.ClickContext;
import net.swofty.type.skyblockgeneric.collection.CollectionCategories;
import net.swofty.type.skyblockgeneric.collection.CollectionCategory;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenCore;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointGardenPersonal;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.enchantment.abstr.ConflictingEnch;
import net.swofty.type.skyblockgeneric.experimentation.ExperimentationRNGMeter;
import net.swofty.type.skyblockgeneric.gui.inventories.GUICreative;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AccessoryComponent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.updater.PlayerItemOrigin;
import net.swofty.type.skyblockgeneric.rngmeter.RNGMeterService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryBagService;
import net.swofty.type.skyblockgeneric.accessory.AccessoryCatalog;
import net.swofty.type.skyblockgeneric.accessory.AccessoryRegistry;
import net.swofty.type.skyblockgeneric.gui.inventories.sbmenu.bags.GUIAccessoryBag;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static net.swofty.type.skyblockgeneric.gui.inventories.centauri.CentauriItemCategory.*;
import static org.junit.jupiter.api.Assertions.*;

class CentauriItemListTest {
    private static final int PAGE_SIZE = 28;
    private static final boolean IN_SERVER_DIRECTORY = Files.exists(Path.of("configuration", "skyblock", "shards.yml"));
    private static final CollectionCategory NO_COLLECTIONS = new CollectionCategory() {
        @Override
        public Material getDisplayIcon() {
            return Material.AIR;
        }

        @Override
        public Text getName() {
            return Text.empty();
        }

        @Override
        public ItemCollection[] getCollections() {
            return new ItemCollection[0];
        }
    };
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (File file : YamlFileUtils.getYamlFiles(Path.of("..", "configuration", "skyblock", "items").toFile())) {
            var items = (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items");
            if (items == null) continue;
            for (Map<String, Object> item : items) {
                // Their names come from a registry that only finds its file from the server directory
                if (!IN_SERVER_DIRECTORY && String.valueOf(item.get("components")).contains("ATTRIBUTE_SHARD")) continue;
                ItemConfigParser.parseItem(item);
            }
        }
        AccessoryRegistry.load(Path.of("..", "configuration", "skyblock", "accessories.yml").toFile());
        replaceMissingCollections(NO_COLLECTIONS);
        Text.translationKeyLookup(key -> key.endsWith(".1"));
    }

    /** Like the shards, the collections are only found from the server directory. */
    private static void replaceMissingCollections(CollectionCategory replacement) throws ReflectiveOperationException {
        Field field = CollectionCategories.class.getDeclaredField("category");
        field.setAccessible(true);
        for (CollectionCategories category : CollectionCategories.values()) {
            if (category.getCategory() == null || category.getCategory() == NO_COLLECTIONS) field.set(category, replacement);
        }
    }

    @AfterAll
    static void restoreCollections() throws ReflectiveOperationException {
        replaceMissingCollections(null);
        Text.translationKeyLookup(_ -> false);
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
    }

    @AfterEach
    void cleanup() {
        ViewNavigator.remove(player);
        PlayerItemOrigin.clearCache(player.getUuid());
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    private List<CentauriItem> list(CentauriItemFilter filter) {
        return filter.apply(CentauriItemCatalog.items(player));
    }

    private CentauriItem entry(ItemType type) {
        return list(CentauriItemFilter.NONE).stream().filter(item -> item.type() == type).findFirst().orElseThrow();
    }

    private void assertAdjacent(ItemType... types) {
        List<ItemType> order = list(CentauriItemFilter.NONE).stream().map(CentauriItem::type).toList();
        int start = order.indexOf(types[0]);
        assertEquals(List.of(types), order.subList(start, start + types.length));
    }

    @Test
    void everyItemIsListedOnce() {
        List<CentauriItem> items = list(CentauriItemFilter.NONE);
        for (ItemType type : ItemType.values()) {
            if (type == ItemType.AIR || type == ItemType.ENCHANTED_BOOK) continue;
            assertEquals(1, items.stream().filter(item -> item.type() == type).count(), type.name());
        }
        assertTrue(items.stream().noneMatch(item -> item.name().isBlank()));
        int inCategories = 0;
        for (CentauriItemCategory category : values()) {
            int size = list(CentauriItemFilter.NONE.withCategory(category)).size();
            if (!category.isAdditional()) inCategories += size;
        }
        assertEquals(items.size(), inCategories);
    }

    @Test
    void familiesStandTogetherInTheirTierOrder() {
        assertAdjacent(ItemType.SPEED_TALISMAN, ItemType.SPEED_RING, ItemType.SPEED_ARTIFACT);
        assertAdjacent(ItemType.TITANIUM_TALISMAN, ItemType.TITANIUM_RING, ItemType.TITANIUM_ARTIFACT, ItemType.TITANIUM_RELIC);
        assertAdjacent(ItemType.CAMPFIRE_TALISMAN_1, ItemType.CAMPFIRE_TALISMAN_2, ItemType.CAMPFIRE_TALISMAN_3);
        assertAdjacent(ItemType.STRONG_DRAGON_HELMET, ItemType.STRONG_DRAGON_CHESTPLATE,
                ItemType.STRONG_DRAGON_LEGGINGS, ItemType.STRONG_DRAGON_BOOTS);
        assertAdjacent(ItemType.CRIMSON_HELMET, ItemType.CRIMSON_CHESTPLATE, ItemType.CRIMSON_LEGGINGS, ItemType.CRIMSON_BOOTS,
                ItemType.HOT_CRIMSON_HELMET, ItemType.HOT_CRIMSON_CHESTPLATE);
        assertAdjacent(ItemType.MOLTEN_NECKLACE, ItemType.MOLTEN_CLOAK, ItemType.MOLTEN_BELT, ItemType.MOLTEN_BRACELET);
        assertAdjacent(ItemType.ROUGH_RUBY_GEM, ItemType.FLAWED_RUBY_GEM, ItemType.FINE_RUBY_GEM,
                ItemType.FLAWLESS_RUBY_GEM, ItemType.PERFECT_RUBY_GEM);
        assertAdjacent(ItemType.BRONZE_GUSHER, ItemType.SILVER_GUSHER, ItemType.GOLD_GUSHER, ItemType.DIAMOND_GUSHER);
    }

    @Test
    void theCategoryFollowsFromTheComponents() {
        assertEquals(ACCESSORIES, entry(ItemType.SPEED_TALISMAN).category());
        assertEquals(ARMOR, entry(ItemType.MINER_ARMOR_HELMET).category());
        assertEquals(EQUIPMENT, entry(ItemType.MOLTEN_BELT).category());
        assertEquals(SWORDS, entry(ItemType.ASPECT_OF_THE_DRAGON).category());
        assertEquals(BOWS, entry(ItemType.JUJU_SHORTBOW).category());
        assertEquals(OTHER_WEAPONS, entry(ItemType.WAND_OF_ATONEMENT).category());
        assertEquals(TOOLS, entry(ItemType.PROMISING_PICKAXE).category());
        assertEquals(TOOLS, entry(ItemType.ROOKIE_HOE).category());
        assertEquals(TOOLS, entry(ItemType.EON_PICKAXE).category());
        assertEquals(FISHING, entry(ItemType.COMMON_HOOK).category());
        assertEquals(PETS, entry(ItemType.BEE_PET).category());
        assertEquals(UPGRADE_ITEMS, entry(ItemType.HOT_POTATO_BOOK).category());
        assertEquals(CONSUMABLES, entry(ItemType.GOD_POTION).category());
        assertEquals(MINIONS, entry(ItemType.COBBLESTONE_MINION).category());
        assertEquals(MINIONS, entry(ItemType.ENCHANTED_LAVA_BUCKET).category());
        assertEquals(COSMETICS, entry(ItemType.BLOOD_RUNE).category());
        assertEquals(COSMETICS, entry(ItemType.PURE_BLACK_DYE).category());
        assertEquals(MATERIALS, entry(ItemType.SUGAR).category());
        assertEquals(MATERIALS, entry(ItemType.ENCHANTED_DIAMOND).category());
        assertEquals(BLOCKS, entry(ItemType.STONE_BRICKS).category());
        assertEquals(MISCELLANEOUS, entry(ItemType.JUMBO_BACKPACK).category());

        for (CentauriItem item : list(CentauriItemFilter.NONE)) {
            SkyBlockItem created = item.create();
            if (created.hasComponent(AccessoryComponent.class)) assertEquals(ACCESSORIES, item.category(), item.name());
            if (created.hasComponent(PetComponent.class)) assertEquals(PETS, item.category(), item.name());
        }
    }

    @Test
    void dungeonAndSlayerItemsKeepTheirOwnCategory() {
        assertTrue(entry(ItemType.HYPERION).categories().containsAll(List.of(SWORDS, DUNGEON)));
        assertTrue(entry(ItemType.WAND_OF_ATONEMENT).categories().containsAll(List.of(OTHER_WEAPONS, SLAYER)));
        assertFalse(entry(ItemType.SPEED_TALISMAN).categories().contains(DUNGEON));
    }

    @Test
    void filtersCombineAndTheSearchMatchesNamesAndIds() {
        CentauriItemFilter filter = CentauriItemFilter.NONE.withCategory(ACCESSORIES).withRarity(Rarity.RARE).withQuery("artifact");
        List<CentauriItem> items = list(filter);
        assertFalse(items.isEmpty());
        assertTrue(items.stream().allMatch(item -> item.category() == ACCESSORIES && item.rarity() == Rarity.RARE
                && item.searchText().contains("artifact")));

        assertEquals(ItemType.ASPECT_OF_THE_DRAGON, list(CentauriItemFilter.NONE.withQuery("Dragon aspect")).getFirst().type());
        assertEquals(ItemType.ASPECT_OF_THE_DRAGON, list(CentauriItemFilter.NONE.withQuery("ASPECT_OF_THE_DRAGON")).getFirst().type());
        assertEquals(ItemType.BONZO_MASK, list(CentauriItemFilter.NONE.withQuery("bonzo's mask")).getFirst().type());
        assertTrue(list(CentauriItemFilter.NONE.withQuery("no such item")).isEmpty());

        List<CentauriItem> finished = list(CentauriItemFilter.NONE.withUnfinishedHidden(true));
        assertTrue(finished.stream().noneMatch(CentauriItem::unfinished));
        assertTrue(finished.size() < list(CentauriItemFilter.NONE).size());
    }

    @Test
    void sortsByNameAndRarity() {
        List<CentauriItem> byName = list(CentauriItemFilter.NONE.withSort(CentauriItemFilter.Sort.NAME));
        List<CentauriItem> byRarity = list(CentauriItemFilter.NONE.withSort(CentauriItemFilter.Sort.RARITY));
        for (int i = 1; i < byName.size(); i++) {
            assertTrue(byName.get(i - 1).name().compareToIgnoreCase(byName.get(i).name()) <= 0);
            assertTrue(byRarity.get(i - 1).rarity().compareTo(byRarity.get(i).rarity()) >= 0);
        }
    }

    @Test
    void enchantedBooksCarryTheirEnchantment() {
        List<CentauriItem> books = list(CentauriItemFilter.NONE.withCategory(ENCHANTED_BOOKS).withQuery("sharpness"));
        assertEquals(EnchantmentType.SHARPNESS.getEnch().getLevelsToApply(player).maximumLevel(), books.size());
        assertEquals(books.size(), books.getLast().create().getAttributeHandler().getEnchantment(EnchantmentType.SHARPNESS).level());
    }

    @Test
    void everyItemRendersForThePlayer() {
        List<String> failed = new ArrayList<>();
        List<CentauriItem> items = list(CentauriItemFilter.NONE);
        GUICreative.CreativeState state = GUICreative.createInitialState(player);
        for (int page = 0; page * PAGE_SIZE < items.size(); page++) {
            ViewSession<GUICreative.CreativeState> session = open((GUICreative.CreativeState) state.withPage(page));
            for (int slot = 0; slot < session.inventory().getSize(); slot++) {
                ItemStack stack = session.inventory().getItemStack(slot);
                int index = page * PAGE_SIZE + slot / 9 * 7 + slot % 9 - 8;
                if (!String.valueOf(stack.get(DataComponents.LORE)).contains("Failed to load lore")) continue;
                // Pets and requirements name a skill, which is only found from the server directory
                boolean namesSkill = items.get(index).category() == PETS
                        || items.get(index).create().hasComponent(ItemRequirementsComponent.class);
                if (IN_SERVER_DIRECTORY || !namesSkill) failed.add(items.get(index).name());
            }
        }
        assertEquals(List.of(), failed);
    }

    @Test
    void pagesCoverTheFilteredItemsWithoutOverlap() {
        GUICreative.CreativeState state = GUICreative.createState(player, CentauriItemFilter.NONE.withCategory(ACCESSORIES));
        var seen = new HashSet<String>();
        int pages = Math.ceilDiv(state.items().size(), PAGE_SIZE);
        assertTrue(pages > 1);
        ViewSession<GUICreative.CreativeState> session = open(state);
        for (int page = 0; page < pages; page++) {
            assertEquals(page, session.state().page());
            for (int slot = 10; slot < 44; slot++) {
                String type = session.inventory().getItemStack(slot).getTag(net.minestom.server.tag.Tag.String("item_type"));
                if (type != null) assertTrue(seen.add(type), type);
            }
            click(session, 53, new Click.Left(53));
        }
        assertEquals(state.items().size(), seen.size());
    }

    @Test
    void claimingAnItemKeepsPageFilterAndSearch() {
        ViewSession<GUICreative.CreativeState> session = open(GUICreative.createState(player,
                CentauriItemFilter.NONE.withCategory(BLOCKS).withQuery("stairs")));
        click(session, 53, new Click.Left(53));
        GUICreative.CreativeState before = session.state();
        assertEquals(1, before.page());

        click(session, 10, new Click.Left(10));
        click(session, 10, new Click.Right(10));

        assertSame(before, session.state());
        assertFalse(session.isClosed());
        assertEquals(List.of(1, 64), player.received.stream().map(SkyBlockItem::getAmount).toList());
        assertEquals(before.items().get(PAGE_SIZE).type(), player.received.getFirst().getItemType());
    }

    @Test
    void theButtonsChangeTheFilterAndReturnToTheFirstPage() {
        ViewSession<GUICreative.CreativeState> session = open(GUICreative.createInitialState(player));
        click(session, 53, new Click.Left(53));
        click(session, 47, new Click.Left(47));
        assertEquals(Rarity.COMMON, session.state().filter().rarity());
        assertEquals(0, session.state().page());
        click(session, 47, new Click.Right(47));
        assertNull(session.state().filter().rarity());
        click(session, 51, new Click.Left(51));
        assertEquals(CentauriItemFilter.Sort.NAME, session.state().filter().sort());
        click(session, 52, new Click.Left(52));
        assertTrue(session.state().filter().unfinishedHidden());

        click(session, 46, new Click.Left(46));
        var categories = ViewNavigator.get(player).getCurrentSession();
        click(categories, 11, new Click.Left(11));
        var list = (GUICreative.CreativeState) ViewNavigator.get(player).getCurrentSession().state();
        assertEquals(session.state().filter().withCategory(ACCESSORIES), list.filter());
    }

    @Test
    void maxItemsReplacesLowerLevelsAndRespectsConflicts() {
        SkyBlockItem sword = new SkyBlockItem(ItemType.ASPECT_OF_THE_DRAGON);
        sword.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.SMITE, 1));

        assertTrue(CentauriItemMaximizer.maximize(player, sword) > 0);

        List<SkyBlockEnchantment> enchantments = sword.getAttributeHandler().getEnchantments().toList();
        List<EnchantmentType> types = enchantments.stream().map(SkyBlockEnchantment::type).toList();
        assertEquals(new HashSet<>(types).size(), types.size());
        assertTrue(types.contains(EnchantmentType.SMITE));
        for (SkyBlockEnchantment enchantment : enchantments) {
            assertEquals(enchantment.type().getEnch().getLevelsToApply(player).maximumLevel(), enchantment.level());
            if (enchantment.type().getEnch() instanceof ConflictingEnch conflicting) {
                assertTrue(conflicting.getConflictingEnchantments().stream()
                        .noneMatch(other -> other != enchantment.type() && types.contains(other)), enchantment.type().name());
            }
        }
        assertEquals(0, CentauriItemMaximizer.maximize(player, sword));
    }

    @Test
    void maxItemsRaisesStarsAndPets() {
        SkyBlockItem helmet = new SkyBlockItem(ItemType.CRIMSON_HELMET);
        double health = helmet.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH);
        CentauriItemMaximizer.maximize(player, helmet);
        assertEquals(10, helmet.getAttributeHandler().getUpgradeLevel());
        assertEquals(health * 1.2, helmet.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH), 1e-6);

        SkyBlockItem pet = new SkyBlockItem(ItemType.BEE_PET);
        CentauriItemMaximizer.maximize(player, pet);
        assertTrue(pet.getAttributeHandler().getPetData().isMaxLevel(pet.getAttributeHandler().getRarity()));
    }

    @Test
    void theToyBoxGrantsGardenCurrenciesAndClearsRngMeters() {
        ViewSession<?> session = ViewNavigator.get(player).push(new GUICentauriToyBox(), new GUICentauriToyBox.State());
        click(session, 29, new Click.Left(29));
        click(session, 30, new Click.Left(30));
        var data = player.getSkyblockDataHandler();
        assertEquals(1_000_000_000, data.get(SkyBlockDataHandler.Data.GARDEN_PERSONAL, DatapointGardenPersonal.class).getValue().getSowdust());
        assertEquals(1_000_000, data.get(SkyBlockDataHandler.Data.GARDEN_CORE, DatapointGardenCore.class).getValue().getCopper());

        RNGMeterService.setProgress(player, ExperimentationRNGMeter.INSTANCE, 500);
        assertEquals(500, RNGMeterService.get(player, ExperimentationRNGMeter.INSTANCE).storedXp());
        click(session, 23, new Click.Left(23));
        assertEquals(0, RNGMeterService.get(player, ExperimentationRNGMeter.INSTANCE).storedXp());
    }

    @Test
    void missingAccessoriesAreLockedUntilASlotIsBought() {
        AccessoryCatalog.best().subList(0, AccessoryBagService.totalSlots(player))
                .forEach(type -> player.getAccessoryBag().add(new SkyBlockItem(type)));
        assertEquals(Set.of(Material.RED_STAINED_GLASS_PANE), missingAccessoryIcons());
        player.getAccessoryPowers().setJacobusUpgrades(1);
        assertEquals(Set.of(Material.GRAY_DYE), missingAccessoryIcons());
    }

    private Set<Material> missingAccessoryIcons() {
        GUIAccessoryBag view = new GUIAccessoryBag();
        ViewSession<GUIAccessoryBag.State> session = ViewNavigator.get(player).replace(view, view.initialState());
        view.onOpen(session.state(), session.context());
        ViewLayout<GUIAccessoryBag.State> layout = new ViewLayout<>(view.configuration().getInventoryType());
        view.layout(layout, session.state(), session.context());
        Set<Material> icons = new HashSet<>();
        for (int index = 0; index < PAGE_SIZE; index++) {
            if (session.state().items().get(index).bagSlot() != null) continue;
            icons.add(layout.components().get(10 + index / 7 * 9 + index % 7).render()
                    .apply(session.state(), session.context()).build().material());
        }
        return icons;
    }

    private ViewSession<GUICreative.CreativeState> open(GUICreative.CreativeState state) {
        return ViewNavigator.get(player).replace(new GUICreative(), state);
    }

    private <S> void click(ViewSession<S> session, int slot, Click click) {
        ViewLayout<S> layout = new ViewLayout<>(session.view().configuration().getInventoryType());
        session.view().layout(layout, session.state(), session.context());
        layout.components().get(slot).onClick().accept(new ClickContext<>(slot, click, player, session.state()), session.context());
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();
        private final List<SkyBlockItem> received = new ArrayList<>();

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "CentauriTest"), new PlayerConnection() {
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
            return testInstance;
        }

        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            received.add(item);
        }
    }
}
