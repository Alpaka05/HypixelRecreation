package net.swofty.type.skyblockgeneric.community;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.item.Material;
import net.minestom.server.network.packet.server.SendablePacket;
import net.minestom.server.network.player.GameProfile;
import net.minestom.server.network.player.PlayerConnection;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.building.PortalDestination;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointItemsInSacks;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.event.custom.CustomBlockBreakEvent;
import net.swofty.type.skyblockgeneric.furniture.FurnitureLimitPool;
import net.swofty.type.skyblockgeneric.furniture.FurniturePlacement;
import net.swofty.type.skyblockgeneric.furniture.HologramSettings;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbiphoneComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.CustomDisplayNameComponent;
import net.swofty.type.skyblockgeneric.item.components.NotFinishedYetComponent;
import net.swofty.type.skyblockgeneric.item.components.RightClickRecipeComponent;
import net.swofty.type.skyblockgeneric.item.components.SackComponent;
import net.swofty.type.skyblockgeneric.item.components.SkullHeadComponent;
import net.swofty.type.skyblockgeneric.item.events.StackingToolEvents;
import net.swofty.type.skyblockgeneric.item.handlers.anvilcombine.AnvilCombineRegistry;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.warps.TravelScrollType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BitsShopItemsTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private static HypixelTypeLoader originalLoader;
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("communitycenter/communitycenter.yml", "communitycenter/sacks.yml", "runes.yml",
                "communitycenter/stackingenchants.yml", "communitycenter/upgradecomponents.yml", "travelscroll.yml",
                "miscellaneous/fuel.yml", "miscellaneous/abiphones.yml", "backpacks.yml", "sacks/miningSacks.yml")) {
            for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(ITEMS.resolve(file).toFile()).get("items")) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
        originalLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(BitsShopItemsTest.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_HUB : null));
        ItemConfigParser.parseItem(Map.of("id", ItemType.DIAMOND_PICKAXE.name(), "material", "DIAMOND_PICKAXE",
                "rarity", "RARE", "components", List.of(Map.of("id", "PICKAXE")))).register();
        ItemConfigParser.parseItem(Map.of("id", ItemType.DIAMOND_HOE.name(), "material", "DIAMOND_HOE",
                "rarity", "RARE", "components", List.of(Map.of("id", "HOE")))).register();
    }

    @AfterAll
    static void restoreLoader() {
        HypixelConst.setTypeLoader(originalLoader);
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
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
    }

    @Test
    void theItemsOfTheShopAreFinished() {
        for (ItemType type : List.of(ItemType.BUILDERS_WAND, ItemType.BLOCK_ZAPPER, ItemType.PORTALIZER, ItemType.HOLOGRAM,
                ItemType.DITTO_BLOB, ItemType.HEAT_CORE, ItemType.HYPER_CATALYST_UPGRADER, ItemType.ABIPHONE_CONTACTS_TRIO,
                ItemType.POCKET_SACK_IN_A_SACK, ItemType.DUNGEON_SACK, ItemType.RUNE_SACK, ItemType.FLOWER_SACK,
                ItemType.DWARVEN_SACK, ItemType.CRYSTAL_HOLLOWS_SACK, ItemType.COMPACT, ItemType.CULTIVATING,
                ItemType.EXPERTISE, ItemType.CHAMPION)) {
            assertFalse(new SkyBlockItem(type).hasComponent(NotFinishedYetComponent.class), type.name());
        }
    }

    @Test
    void upgradeComponentsShowAndMakeTheirRecipes() {
        assertEquals(List.of(ItemType.MAGMA_BUCKET, ItemType.PLASMA_BUCKET),
                new SkyBlockItem(ItemType.HEAT_CORE).getComponent(RightClickRecipeComponent.class).getRecipeItems());
        var recipe = new SkyBlockItem(ItemType.HYPER_CATALYST).getComponent(CraftableComponent.class).getRecipes().getFirst();
        assertEquals(8, recipe.getResult().getAmount());
        assertTrue(java.util.Arrays.stream(recipe.getRecipeDisplay())
                .anyMatch(item -> item.getItemType() == ItemType.HYPER_CATALYST_UPGRADER));
    }

    @Test
    void pocketSacksTripleTheCapacityAtFirstAndStopAfterThree() {
        SkyBlockItem sack = new SkyBlockItem(ItemType.FLOWER_SACK);
        SkyBlockItem pocket = new SkyBlockItem(ItemType.POCKET_SACK_IN_A_SACK);
        List<Integer> capacities = new ArrayList<>();
        for (int use = 0; use < 3; use++) {
            sack = AnvilCombineRegistry.combine(player, sack, pocket);
            capacities.add(sack.getComponent(SackComponent.class).getCapacity(sack));
        }
        assertEquals(List.of(60_480, 100_800, 141_120), capacities);
        assertEquals("<7>Capacity: <e>141,120 of each item",
                sack.getComponent(SackComponent.class).withCapacity(sack, "<7>Capacity: <e>20,160 of each item"));
        assertEquals(null, AnvilCombineRegistry.combine(player, sack, pocket));

        player.getInventory().setItemStack(9, sack.getItemStack());
        assertEquals(141_120, player.getMaxSackStorage(ItemType.FLOWER_SACK));
        assertTrue(player.canInsertItemIntoSacks(ItemType.POPPY, 141_120));
        assertFalse(player.canInsertItemIntoSacks(ItemType.POPPY, 141_121));
    }

    @Test
    void theRuneSackKeepsTheLevelsApart() {
        player.getInventory().setItemStack(9, new SkyBlockItem(ItemType.RUNE_SACK).getItemStack());
        assertFalse(player.canInsertItemIntoSacks(ItemType.BLOOD_RUNE, 1));
        for (int count = 0; count < 64; count++) assertTrue(player.putRuneIntoSack(rune(2)));
        assertFalse(player.putRuneIntoSack(rune(2)));
        assertTrue(player.putRuneIntoSack(rune(3)));

        DatapointItemsInSacks datapoint = new DatapointItemsInSacks("test", player.getSackItems());
        DatapointItemsInSacks loaded = new DatapointItemsInSacks("test");
        loaded.deserializeValue(datapoint.getSerializedValue());
        assertEquals(0, loaded.getValue().getAmount(rune(1)));
        assertEquals(64, loaded.getValue().getAmount(rune(2)));
        assertEquals(1, loaded.getValue().getAmount(rune(3)));
    }

    @Test
    void sacksSavedBeforeTheRuneSackStillLoad() throws Exception {
        DatapointItemsInSacks loaded = new DatapointItemsInSacks("test");
        loaded.deserializeValue("{\"COBBLESTONE\":12}");
        assertEquals(12, loaded.getValue().getAmount(ItemType.COBBLESTONE));
    }

    @Test
    void triosRaiseTheContactLimitUpToTwentyFiveTimes() {
        SkyBlockItem abiphone = new SkyBlockItem(ItemType.ABIPHONE_BASIC);
        assertEquals(6, abiphone.getComponent(AbiphoneComponent.class).getMaxContacts(player));
        for (int use = 0; use < 27; use++) {
            player.getInventory().setItemStack(9, new SkyBlockItem(ItemType.ABIPHONE_CONTACTS_TRIO).getItemStack());
            AbiphoneComponent.useTrio(player);
        }
        assertEquals(6 + 75, abiphone.getComponent(AbiphoneComponent.class).getMaxContacts(player));
        assertEquals(1, player.countItem(ItemType.ABIPHONE_CONTACTS_TRIO));
    }

    @Test
    void everyTravelScrollTurnsIntoAPortal() {
        for (TravelScrollType scroll : TravelScrollType.values()) assertNotNull(PortalDestination.of(scroll), scroll.name());

        SkyBlockItem portal = AnvilCombineRegistry.combine(player, new SkyBlockItem(ItemType.HUB_CASTLE_TRAVEL_SCROLL),
                new SkyBlockItem(ItemType.PORTALIZER));
        assertEquals(ItemType.HUB_CASTLE_PORTAL, new SkyBlockItem(portal.getItemStack()).getItemType());
        assertEquals(null, AnvilCombineRegistry.combine(player, new SkyBlockItem(ItemType.HUB_CASTLE_TRAVEL_SCROLL, 2),
                new SkyBlockItem(ItemType.PORTALIZER)));
        assertEquals(null, AnvilCombineRegistry.combine(player, new SkyBlockItem(ItemType.HEAT_CORE),
                new SkyBlockItem(ItemType.PORTALIZER)));
    }

    @Test
    void aDittoBlobCopiesTheHeadButNeverSwallowsBackpackContents() {
        SkyBlockItem core = new SkyBlockItem(ItemType.HEAT_CORE);
        String texture = core.getComponent(SkullHeadComponent.class).getSkullTexture(core);
        SkyBlockItem blob = new SkyBlockItem(ItemType.DITTO_BLOB);

        SkyBlockItem decoration = new SkyBlockItem(AnvilCombineRegistry.combine(player, core, blob).getItemStack());
        assertEquals(ItemType.DITTO_DECORATION, decoration.getItemType());
        assertEquals(texture, decoration.getComponent(SkullHeadComponent.class).getSkullTexture(decoration));
        assertEquals("Heat Core", decoration.getComponent(CustomDisplayNameComponent.class).getDisplayName(decoration).plain());

        SkyBlockItem backpack = new SkyBlockItem(ItemType.SMALL_BACKPACK);
        assertNotNull(AnvilCombineRegistry.combine(player, backpack, blob));
        backpack.getAttributeHandler().getBackpackData().items().add(core.toUnderstandable());
        assertEquals(null, AnvilCombineRegistry.combine(player, backpack, blob));
        assertEquals(null, AnvilCombineRegistry.combine(player, new SkyBlockItem(ItemType.HYPER_CATALYST), blob));
    }

    @Test
    void compactCountsMinedBlocksAndCultivatingHarvestedCrops() {
        hold(ItemType.DIAMOND_PICKAXE, EnchantmentType.COMPACT);
        for (int block = 0; block < 100; block++) breakBlock(Material.COBBLESTONE, ItemType.COBBLESTONE, 5, false);
        breakBlock(Material.COBBLESTONE, ItemType.COBBLESTONE, 5, true);
        breakBlock(Material.WHEAT, ItemType.WHEAT, 5, false);
        assertEquals(100, progress(EnchantmentType.COMPACT));
        assertEquals(2, level(EnchantmentType.COMPACT));

        hold(ItemType.DIAMOND_HOE, EnchantmentType.CULTIVATING);
        for (int block = 0; block < 250; block++) breakBlock(Material.WHEAT, ItemType.WHEAT, 4, false);
        breakBlock(Material.WHEAT, ItemType.WHEAT, 4, true);
        breakBlock(Material.COBBLESTONE, ItemType.COBBLESTONE, 5, false);
        assertEquals(1_000, progress(EnchantmentType.CULTIVATING));
        assertEquals(2, level(EnchantmentType.CULTIVATING));
    }

    @Test
    void theNewStackingEnchantmentsFitTheirTools() {
        assertNotNull(combineBook(ItemType.COMPACT, ItemType.DIAMOND_PICKAXE));
        assertEquals(null, combineBook(ItemType.COMPACT, ItemType.DIAMOND_HOE));
        assertNotNull(combineBook(ItemType.CULTIVATING, ItemType.DIAMOND_HOE));
        assertEquals(null, combineBook(ItemType.CULTIVATING, ItemType.DIAMOND_PICKAXE));

        var statistics = EnchantmentType.CULTIVATING.getEnch().getStatistics(10);
        assertEquals(10, statistics.getBase(ItemStatistic.FARMING_WISDOM));
        assertEquals(20, statistics.getBase(ItemStatistic.FARMING_FORTUNE));
        assertEquals(10, EnchantmentType.COMPACT.getEnch().getStatistics(10).getBase(ItemStatistic.MINING_WISDOM));
    }

    @Test
    void hologramSettingsAreStoredWithTheirPlacement() {
        FurniturePlacement placement = new FurniturePlacement(UUID.randomUUID(), "hologram", FurnitureLimitPool.FURNITURE,
                "Hologram", 1, 2, 3, 1.5, 2, 3.5, "HOLOGRAM");
        assertFalse(placement.serialize().containsKey("settings"));
        assertEquals(placement, FurniturePlacement.deserialize(placement.serialize()));

        HologramSettings settings = HologramSettings.of(placement).withLine(1, "&aHello").withNextParticles().withModelHidden(true);
        HologramSettings loaded = HologramSettings.of(FurniturePlacement.deserialize(
                placement.withSettings(settings.serialize()).serialize()));
        assertEquals(settings, loaded);
        assertFalse(loaded.withLine(1, "").modelHidden());
    }

    private SkyBlockItem combineBook(ItemType book, ItemType tool) {
        player.setLevel(30);
        return AnvilCombineRegistry.combine(player, new SkyBlockItem(tool), new SkyBlockItem(book));
    }

    private void hold(ItemType tool, EnchantmentType enchantment) {
        SkyBlockItem item = new SkyBlockItem(tool);
        item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(enchantment, 1));
        player.setItemInMainHand(item.getItemStack());
    }

    private void breakBlock(Material material, ItemType drop, int amount, boolean playerPlaced) {
        new StackingToolEvents().onBreak(new CustomBlockBreakEvent(player, material, new BlockVec(0, 0, 0),
                List.of(new SkyBlockItem(drop, amount)), playerPlaced));
    }

    private long progress(EnchantmentType type) {
        return new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getStackingProgress(type);
    }

    private int level(EnchantmentType type) {
        return new SkyBlockItem(player.getItemInMainHand()).getAttributeHandler().getEnchantment(type).level();
    }

    private static SkyBlockItem rune(int level) {
        SkyBlockItem rune = new SkyBlockItem(ItemType.BLOOD_RUNE);
        rune.getAttributeHandler().setRuneLevel(level);
        return rune;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "BitsShop"), new PlayerConnection() {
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
            getInventory().addItemStack(item.getItemStack());
        }
    }
}
