package net.swofty.type.skyblockgeneric.building;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.BlockVec;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.instance.block.BlockFace;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.generic.HypixelConst;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.data.domain.PlayerDataService;
import net.swofty.type.skyblockgeneric.block.attribute.BlockAttribute;
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.garden.WorldBuildLimits;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuildingToolsTest {
    private static final BlockVec ORIGIN = new BlockVec(0, 40, 0);
    private static HypixelTypeLoader originalLoader;
    private InstanceContainer world;
    private BuildingTestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (File file : YamlFileUtils.getYamlFiles(new File("../configuration/skyblock/items/vanilla/blocks"))) {
            var items = (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items");
            if (items != null) items.forEach(ItemConfigParser::parseItem);
        }
        if (BlockAttribute.getPossibleAttributes().isEmpty()) BlockAttribute.registerBlockAttributes();
        originalLoader = HypixelConst.getTypeLoader();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(BuildingToolsTest.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_GARDEN : null));
    }

    @AfterAll
    static void restoreLoader() {
        HypixelConst.setTypeLoader(originalLoader);
    }

    @BeforeEach
    void createWorld() {
        world = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) world.loadChunk(x, z).join();
        player = new BuildingTestPlayer(world);
        SkyBlockDataHandler handler = SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID());
        // Without an owner nothing is written through to Redis
        for (SkyBlockDataHandler.Data data : SkyBlockDataHandler.Data.values()) handler.get(data).setUser(null);
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(), handler);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        MinecraftServer.getInstanceManager().unregisterInstance(world);
    }

    @Test
    void theWandExtendsConnectedFacesAndUsesOneItemPerBlock() {
        platform(1, Block.COBBLESTONE);
        carry(ItemType.COBBLESTONE, 20);

        assertTrue(BuildersWand.build(player, ORIGIN, BlockFace.TOP));

        assertEquals(9, count(Block.COBBLESTONE, 41));
        assertEquals(11, carried(ItemType.COBBLESTONE));
        assertTrue(BuildingBlocks.isPlayerPlaced(world.getBlock(0, 41, 0)));
    }

    @Test
    void theWandStopsWhenTheItemsRunOut() {
        platform(1, Block.COBBLESTONE);
        carry(ItemType.COBBLESTONE, 4);

        assertTrue(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertEquals(4, count(Block.COBBLESTONE, 41));
        assertEquals(0, carried(ItemType.COBBLESTONE));

        assertFalse(BuildersWand.build(player, ORIGIN.add(5, 0, 0), BlockFace.TOP));
        assertFalse(BuildersWand.build(player, ORIGIN, BlockFace.BOTTOM));
        assertEquals(0, count(Block.COBBLESTONE, 39));
    }

    @Test
    void theStorageOfTheWandIsUsedAfterTheInventory() {
        platform(1, Block.COBBLESTONE);
        SkyBlockItem wand = new SkyBlockItem(ItemType.BUILDERS_WAND);
        BuildersWand.store(wand, List.of(new SkyBlockItem(ItemType.COBBLESTONE, 3), new SkyBlockItem(ItemType.COBBLESTONE, 64)));
        player.setItemInMainHand(wand.getItemStack());
        player.getInventory().setItemStack(5, new SkyBlockItem(ItemType.COBBLESTONE, 4).getItemStack());

        assertTrue(BuildersWand.build(player, ORIGIN, BlockFace.TOP));

        assertEquals(9, count(Block.COBBLESTONE, 41));
        assertEquals(0, carried(ItemType.COBBLESTONE));
        assertEquals(List.of(62), BuildersWand.storage(new SkyBlockItem(player.getItemInMainHand())).stream()
                .map(SkyBlockItem::getAmount).toList());
    }

    @Test
    void undoingTheWandReturnsOnlyBlocksThatAreStillThere() {
        platform(1, Block.COBBLESTONE);
        carry(ItemType.COBBLESTONE, 9);
        BuildersWand.build(player, ORIGIN, BlockFace.TOP);
        world.setBlock(0, 41, 0, Block.AIR);
        world.setBlock(1, 41, 0, Block.DIRT);

        BuildersWand.undo(player);
        assertEquals(7, carried(ItemType.COBBLESTONE));
        assertEquals(0, count(Block.COBBLESTONE, 41));
        assertTrue(world.getBlock(1, 41, 0).compare(Block.DIRT));

        BuildersWand.undo(player);
        assertEquals(7, carried(ItemType.COBBLESTONE));
    }

    @Test
    void theWandRefusesMoreThanItsLimit() {
        platform(8, Block.COBBLESTONE);
        carry(ItemType.COBBLESTONE, 64);

        assertFalse(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertEquals(0, count(Block.COBBLESTONE, 41));
        assertEquals(64, carried(ItemType.COBBLESTONE));
    }

    @Test
    void guestsAndPublicIslandsAreProtected() {
        platform(1, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));
        carry(ItemType.COBBLESTONE, 20);

        player.guest = true;
        assertFalse(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertFalse(BlockZapper.zap(player, ORIGIN));
        player.guest = false;
        player.publicIsland = true;
        assertFalse(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertFalse(BlockZapper.zap(player, ORIGIN));

        assertEquals(9, count(Block.COBBLESTONE, 40));
        assertEquals(0, count(Block.COBBLESTONE, 41));
        assertEquals(20, carried(ItemType.COBBLESTONE));
    }

    @Test
    void nothingIsBuiltOutsideOfTheIsland() {
        platform(1, Block.COBBLESTONE);
        carry(ItemType.COBBLESTONE, 20);
        player.limits = new WorldBuildLimits(-30, 0, -30, 30);

        assertTrue(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertEquals(6, count(Block.COBBLESTONE, 41));
        assertEquals(14, carried(ItemType.COBBLESTONE));
    }

    @Test
    void doubleSlabsAreWorthTwoItemsForBothTools() {
        world.setBlock(ORIGIN, Block.OAK_SLAB.withProperty("type", "double"));
        carry(ItemType.OAK_SLAB, 2);

        assertTrue(BuildersWand.build(player, ORIGIN, BlockFace.TOP));
        assertEquals(0, carried(ItemType.OAK_SLAB));
        assertTrue(BlockZapper.zap(player, ORIGIN.add(0, 1, 0)));
        assertEquals(2, carried(ItemType.OAK_SLAB));
    }

    @Test
    void theZapperOnlyTakesConnectedBlocksThatWerePlaced() {
        platform(1, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));
        world.setBlock(2, 40, 0, Block.COBBLESTONE);
        world.setBlock(9, 40, 9, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));

        assertFalse(BlockZapper.zap(player, new BlockVec(2, 40, 0)));
        assertTrue(BlockZapper.zap(player, ORIGIN));

        assertEquals(9, carried(ItemType.COBBLESTONE));
        assertEquals(2, count(Block.COBBLESTONE, 40));
    }

    @Test
    void theZapperStopsAtItsLimit() {
        platform(8, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));

        assertTrue(BlockZapper.zap(player, ORIGIN));
        assertEquals(164, carried(ItemType.COBBLESTONE));
        assertEquals(17 * 17 - 164, count(Block.COBBLESTONE, 40));
    }

    @Test
    void undoingAZapNeedsTheItemsAndFreePlaces() {
        platform(1, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));
        BlockZapper.zap(player, ORIGIN);
        world.setBlock(0, 40, 0, Block.DIRT);
        player.takeItem(ItemType.COBBLESTONE, 4);

        BlockZapper.undo(player);

        assertEquals(5, count(Block.COBBLESTONE, 40));
        assertEquals(0, carried(ItemType.COBBLESTONE));
        assertTrue(world.getBlock(0, 40, 0).compare(Block.DIRT));
    }

    @Test
    void aFullInventoryKeepsTheBlocksWhereTheyAre() {
        platform(1, Block.COBBLESTONE.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));
        for (int slot = 0; slot < 36; slot++) {
            player.getInventory().setItemStack(slot, new SkyBlockItem(ItemType.DIRT, 64).getItemStack());
        }

        assertFalse(BlockZapper.zap(player, ORIGIN));
        assertEquals(9, count(Block.COBBLESTONE, 40));
    }

    @Test
    void blocksThatHoldSomethingOrStandForSeveralItemsAreLeftAlone() {
        for (Block block : List.of(Block.WHEAT, Block.CHEST, Block.PLAYER_HEAD, Block.WHITE_BED, Block.OAK_DOOR, Block.CANDLE,
                Block.SUNFLOWER, Block.SNOW, Block.WATER, Block.AIR, Block.COBBLESTONE.withTag(IslandPortals.DESTINATION_TAG, "x"))) {
            assertNull(BuildingBlocks.itemOf(block), block.name());
        }
        assertEquals(ItemType.COBBLESTONE, BuildingBlocks.itemOf(Block.COBBLESTONE));
        assertEquals(ItemType.OAK_STAIRS, BuildingBlocks.itemOf(Block.OAK_STAIRS));
    }

    @Test
    void theGroundOfCropsCannotBeZapped() {
        world.setBlock(ORIGIN, Block.SOUL_SAND.withTag(BuildingBlocks.PLAYER_PLACED_TAG, true));
        world.setBlock(ORIGIN.add(0, 1, 0), Block.NETHER_WART);
        assertFalse(BlockZapper.zap(player, ORIGIN));
    }

    @Test
    void portalsNeedFreeSpaceAndDisappearWithoutTouchingOtherBlocks() {
        IslandPortals portals = new IslandPortals(null);
        IslandPortals.Portal portal = new IslandPortals.Portal(UUID.randomUUID(), PortalDestination.HUB_CASTLE,
                new BlockVec(0, 40, 0), false);
        assertTrue(IslandPortals.hasSpace(player, portal));

        portals.build(portal, world);
        Block inside = world.getBlock(0, 41, 0);
        assertEquals(PortalDestination.HUB_CASTLE, PortalDestination.of(inside));
        assertEquals("z", inside.getProperty("axis"));
        assertEquals(portal.id(), IslandPortals.idOf(inside));
        assertTrue(IslandPortals.isPortal(world.getBlock(0, 40, 2)));
        assertNull(BuildingBlocks.itemOf(world.getBlock(0, 40, 2)));
        assertFalse(IslandPortals.hasSpace(player, portal));

        world.setBlock(0, 40, 2, Block.DIRT);
        portals.remove(portal.id(), world);
        assertTrue(world.getBlock(0, 41, 0).air());
        assertTrue(world.getBlock(0, 40, 2).compare(Block.DIRT));
    }

    private void platform(int radius, Block block) {
        for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) world.setBlock(x, 40, z, block);
    }

    private int count(Block block, int y) {
        int count = 0;
        for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) if (world.getBlock(x, y, z).compare(block)) count++;
        return count;
    }

    private void carry(ItemType type, int amount) {
        player.getInventory().setItemStack(4, new SkyBlockItem(type, amount).getItemStack());
    }

    private int carried(ItemType type) {
        return player.countItem(type);
    }
}
