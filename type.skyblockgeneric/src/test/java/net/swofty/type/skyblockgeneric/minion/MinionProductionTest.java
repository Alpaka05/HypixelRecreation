package net.swofty.type.skyblockgeneric.minion;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.minestom.server.item.Material;
import net.minestom.server.timer.Scheduler;
import net.minestom.server.utils.Direction;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.MinionEntityImpl;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionShippingComponent;
import net.swofty.type.skyblockgeneric.item.components.SellableComponent;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensions;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionShippingExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinionProductionTest {
    private static final Pos MINION = new Pos(8, 42, 8);
    private static final int ACTIONS = 600;
    private InstanceContainer island;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @BeforeEach
    void createIsland() {
        island = newIsland();
    }

    @AfterEach
    void cleanup() {
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
        List.copyOf(MinionEntityImpl.getActiveMinions()).forEach(MinionEntityImpl::remove);
    }

    @ParameterizedTest
    @CsvSource({
            "WHEAT,WHEAT", "CARROT,CARROT", "POTATO,POTATO", "PUMPKIN,PUMPKIN",
            "MELON,MELON_SLICE", "MUSHROOM,RED_MUSHROOM", "CACTUS,CACTUS", "SUGAR_CANE,SUGAR_CANE",
            "NETHER_WART,NETHER_WART", "OAK,OAK_LOG", "SPRUCE,SPRUCE_LOG", "BIRCH,BIRCH_LOG",
            "DARK_OAK,DARK_OAK_LOG", "ACACIA,ACACIA_LOG", "JUNGLE,JUNGLE_LOG", "FISHING,RAW_FISH",
            "ZOMBIE,ROTTEN_FLESH", "SKELETON,BONE", "SPIDER,STRING", "CAVE_SPIDER,SPIDER_EYE",
            "CREEPER,GUNPOWDER", "ENDERMAN,ENDER_PEARL", "SLIME,SLIME_BALL", "MAGMA_CUBE,MAGMA_CREAM",
            "BLAZE,BLAZE_ROD", "GHAST,GHAST_TEAR", "COW,RAW_BEEF", "PIG,PORKCHOP",
            "CHICKEN,RAW_CHICKEN", "RABBIT,RABBIT"
    })
    void producesItsMainItem(MinionRegistry type, ItemType mainItem) {
        layOut(type, island);
        IslandMinionData.IslandMinion minion = place(type);

        assertTrue(meetsExpectations(minion));
        Map<ItemType, Integer> produced = work(minion, island);

        assertTrue(produced.getOrDefault(mainItem, 0) > 0, () -> "produced " + produced);
        assertTrue(meetsExpectations(minion), "minion must not break its own layout");
    }

    @ParameterizedTest
    @CsvSource({
            "COAL,COAL,1,1", "IRON,IRON_ORE,1,1", "GOLD,GOLD_ORE,1,1", "DIAMOND,DIAMOND,1,1",
            "EMERALD,EMERALD,1,1", "QUARTZ,QUARTZ,1,1", "LAPIS,LAPIS_LAZULI,4,8", "REDSTONE,REDSTONE,3,6",
            "MITHRIL,MITHRIL,2,2", "GLOWSTONE,GLOWSTONE_DUST,2,4", "SNOW,SNOWBALL,4,4", "HARD_STONE,HARD_STONE,2,2",
            "CLAY,CLAY_BALL,4,4", "COCOA_BEANS,COCOA_BEANS,3,3", "COBBLESTONE,COBBLESTONE,1,1", "OBSIDIAN,OBSIDIAN,1,1",
            "ENDSTONE,END_STONE,1,1", "GRAVEL,GRAVEL,1,1", "SAND,SAND,1,1", "ICE,ICE,1,1"
    })
    void harvestsTheRightAmountAndStoresIt(MinionRegistry type, ItemType item, int minimum, int maximum) {
        IslandMinionData.IslandMinion minion = place(type);
        MinionAction action = minion.getMinion().asSkyBlockMinion().getAction();
        Set<Integer> amounts = new TreeSet<>();

        for (int i = 0; i < ACTIONS; i++) {
            assertTrue(meetsExpectations(minion), "minion must not break its own layout");
            List<SkyBlockItem> harvest = perform(action, minion, island);
            for (SkyBlockItem harvested : harvest) {
                assertEquals(item, harvested.getAttributeHandler().getPotentialType());
                amounts.add(harvested.getAmount());
            }
            MinionAction.onMinionIteration(minion, minion.getMinion().asSkyBlockMinion(), harvest);
        }

        assertEquals(IntStream.rangeClosed(minimum, maximum).boxed().collect(Collectors.toSet()), amounts);
        assertEquals(1, minion.getItemsInMinion().size());
        assertEquals(minion.getMinion().asSkyBlockMinion().getTiers().getFirst().storage(),
                minion.getItemsInMinion().getFirst().getAmount());
        assertTrue(minion.isStorageFull());
    }

    @Test
    void hopperSellsOnlyWhatDoesNotFit() {
        ConfigurableSkyBlockItem hopper = new ConfigurableSkyBlockItem("BUDGET_HOPPER", Material.HOPPER, List.of(), Map.of());
        hopper.addComponent(new MinionShippingComponent(50), true);
        hopper.register();
        ConfigurableSkyBlockItem clay = new ConfigurableSkyBlockItem("CLAY_BALL", Material.CLAY_BALL, List.of(), Map.of());
        clay.addComponent(new SellableComponent(3), true);
        clay.register();

        try {
            IslandMinionData.IslandMinion minion = place(MinionRegistry.CLAY);
            minion.addItem(new SkyBlockItem(ItemType.CLAY_BALL, 62));
            MinionShippingExtension shipping = new MinionShippingExtension(ItemType.BUDGET_HOPPER, null);
            minion.getExtensionData().setData(MinionExtensions.SHIPPING_SLOT.getSlots()[0], shipping);

            MinionAction.onMinionIteration(minion, minion.getMinion().asSkyBlockMinion(),
                    List.of(new SkyBlockItem(ItemType.CLAY_BALL, 4)));

            assertEquals(64, minion.getItemsInMinion().getFirst().getAmount());
            assertEquals("BUDGET_HOPPER:2.0:3.0", shipping.toString());
        } finally {
            new ConfigurableSkyBlockItem("BUDGET_HOPPER", Material.HOPPER, List.of(), Map.of()).register();
            new ConfigurableSkyBlockItem("CLAY_BALL", Material.CLAY_BALL, List.of(), Map.of()).register();
        }
    }

    @Test
    void fullMinionWithSeveralSlotsStopsUntilItIsEmptied() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 2);
        minion.getMinionEntity().setInstance(island, MINION.add(0.5, 0, 0.5)).join();
        minion.addItem(new SkyBlockItem(ItemType.COBBLESTONE, 191));
        MinionHandler.InternalMinionTags tags = minion.getInternalMinionTags();

        tickHandler();
        assertEquals(MinionHandler.InternalMinionTags.State.IDLE, tags.getState());

        minion.addItem(new SkyBlockItem(ItemType.COBBLESTONE, 1));
        tickHandler();
        assertEquals(MinionHandler.InternalMinionTags.State.BAD_FULL, tags.getState());

        minion.setItemsInMinion(new ArrayList<>());
        tickHandler();
        assertEquals(MinionHandler.InternalMinionTags.State.IDLE, tags.getState());
    }

    @Test
    void fullMinionFinishesItsLastHarvest() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE);
        minion.getMinionEntity().setInstance(island, MINION.add(0.5, 0, 0.5)).join();
        minion.addItem(new SkyBlockItem(ItemType.COBBLESTONE, 64));
        MinionHandler.InternalMinionTags tags = minion.getInternalMinionTags();
        AtomicInteger harvests = new AtomicInteger();
        tags.setPoints(Collections.nCopies(7, MINION.add(2, -1, 0)));
        tags.setAction(harvests::incrementAndGet);
        tags.setState(MinionHandler.InternalMinionTags.State.ROTATING);

        for (int i = 0; i < 10; i++) tickHandler();

        assertEquals(1, harvests.get());
        assertEquals(MinionHandler.InternalMinionTags.State.BAD_FULL, tags.getState());
    }

    private static void tickHandler() {
        new MinionHandler(Scheduler.newScheduler()).start();
    }

    @Test
    void cocoaBeansAreRipeAndAttachedToALog() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COCOA_BEANS);
        work(minion, island);

        int planted = 0;
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                Block block = island.getBlock(MINION.add(x, 0, z));
                if (!block.compare(Block.COCOA)) continue;
                planted++;
                Direction facing = Direction.valueOf(block.getProperty("facing").toUpperCase());
                assertEquals("2", block.getProperty("age"));
                assertTrue(island.getBlock(MINION.add(x + facing.normalX(), 0, z + facing.normalZ())).compare(Block.JUNGLE_LOG));
            }
        }
        assertTrue(planted >= 11, "planted " + planted);
    }

    @Test
    void combatMinionIgnoresMobsOnOtherIslands() {
        InstanceContainer otherIsland = newIsland();
        IslandMinionData.IslandMinion minion = place(MinionRegistry.SKELETON);
        MinionAction action = minion.getMinion().asSkyBlockMinion().getAction();
        perform(action, minion, otherIsland);

        assertEquals(List.of(), perform(action, minion, island));
        assertEquals(2, SkyBlockMob.getMobs().size());
    }

    private static InstanceContainer newIsland() {
        InstanceContainer instance = MinecraftServer.getInstanceManager().createInstanceContainer();
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) instance.loadChunk(x, z).join();
        return instance;
    }

    private static void layOut(MinionRegistry type, InstanceContainer island) {
        Block soil = switch (type) {
            case WHEAT, CARROT, POTATO, PUMPKIN, MELON -> Block.DIRT;
            case MUSHROOM -> Block.MYCELIUM;
            case NETHER_WART -> Block.SOUL_SAND;
            case CACTUS -> Block.SAND;
            case SUGAR_CANE, OAK, SPRUCE, BIRCH, DARK_OAK, ACACIA, JUNGLE -> Block.GRASS_BLOCK;
            case FISHING -> Block.WATER;
            default -> Block.AIR;
        };
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                boolean water = type == MinionRegistry.SUGAR_CANE
                        && (Math.abs(x) == 2 && z == 0 || Math.abs(x) == 1 && Math.abs(z) == 2);
                island.setBlock(MINION.add(x, -1, z), water ? Block.WATER : soil);
            }
        }
    }

    private boolean meetsExpectations(IslandMinionData.IslandMinion minion) {
        return minion.getMinion().asSkyBlockMinion().getExpectations().stream()
                .allMatch(expectation -> expectation.meetsExpectation(island, minion));
    }

    private static Map<ItemType, Integer> work(IslandMinionData.IslandMinion minion, InstanceContainer island) {
        MinionAction action = minion.getMinion().asSkyBlockMinion().getAction();
        Map<ItemType, Integer> produced = new EnumMap<>(ItemType.class);
        for (int i = 0; i < ACTIONS; i++) {
            for (SkyBlockItem item : perform(action, minion, island)) {
                produced.merge(item.getAttributeHandler().getPotentialType(), item.getAmount(), Integer::sum);
            }
        }
        return produced;
    }

    private static List<SkyBlockItem> perform(MinionAction action, IslandMinionData.IslandMinion minion, InstanceContainer island) {
        MinionAction.MinionActionEvent event = new MinionAction.MinionActionEvent();
        List<SkyBlockItem> items = action.onAction(event, minion, island);
        event.getAction().run();
        return items;
    }

    private static IslandMinionData.IslandMinion place(MinionRegistry type) {
        return place(type, 1);
    }

    private static IslandMinionData.IslandMinion place(MinionRegistry type, int tier) {
        IslandMinionData.IslandMinion minion = new IslandMinionData.IslandMinion(
                UUID.randomUUID(), MINION, type, tier, new ArrayList<>(), 0,
                System.currentTimeMillis(), null, new MinionHandler.InternalMinionTags(),
                new MinionExtensionData(), false);
        minion.setMinionEntity(new MinionEntityImpl(minion, type.asSkyBlockMinion()));
        return minion;
    }
}
