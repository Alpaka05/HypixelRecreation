package net.swofty.type.skyblockgeneric.minion;

import net.swofty.type.skyblockgeneric.beacon.IslandBeacon;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributeMinionData;
import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.minestom.server.instance.block.Block;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemQuantifiable;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent;
import net.swofty.type.skyblockgeneric.item.components.EnchantedComponent;
import net.swofty.type.skyblockgeneric.item.components.MinionFuelComponent;
import net.swofty.type.skyblockgeneric.item.components.MinionShippingComponent;
import net.swofty.type.skyblockgeneric.item.components.SellableComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensions;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionFuelExtension;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionShippingExtension;
import net.swofty.type.skyblockgeneric.minion.extension.extensions.MinionUpgradeExtension;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinionStorageTest {
    private static final Pos MINION = new Pos(8, 42, 8);
    private static final long HOUR = 3_600_000;
    private static final long NOW = 1_800_000_000_000L;
    private static final List<ItemType> CONFIGURED = List.of(ItemType.ENCHANTED_COBBLESTONE, ItemType.COAL,
            ItemType.CATALYST, ItemType.ENCHANTED_LAVA_BUCKET, ItemType.BUDGET_HOPPER, ItemType.COBBLESTONE);
    private InstanceContainer island;

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        configure(ItemType.ENCHANTED_COBBLESTONE, new EnchantedComponent(
                SkyBlockRecipe.RecipeType.MINING, "ENCHANTED_COBBLESTONE", "COBBLESTONE"));
        configure(ItemType.COAL, new MinionFuelComponent(5, HOUR / 2));
        configure(ItemType.CATALYST, new MinionFuelComponent(0, 3 * HOUR, 3));
        configure(ItemType.ENCHANTED_LAVA_BUCKET, new MinionFuelComponent(25, 0));
        configure(ItemType.BUDGET_HOPPER, new MinionShippingComponent(50));
        configure(ItemType.COBBLESTONE, new SellableComponent(1));
    }

    @AfterAll
    static void restore() {
        CONFIGURED.forEach(type -> new ConfigurableSkyBlockItem(type.name(), type.material, List.of(), Map.of()).register());
    }

    @BeforeEach
    void createIsland() {
        island = MinecraftServer.getInstanceManager().createInstanceContainer();
    }

    @Test
    void itemsAreKeptInStacks() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 2);

        assertEquals(8, minion.addItem(new SkyBlockItem(ItemType.COBBLESTONE, 200)));
        assertEquals(List.of(64, 64, 64), amounts(minion));

        assertEquals(64, minion.takeStack(1).getAmount());
        assertNull(minion.takeStack(2));
        assertEquals(List.of(64, 64), amounts(minion));
    }

    @Test
    void storageChestAddsSlotsAndIsSaved() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 1);
        minion.setStorage(new IslandMinionData.Storage(MinionStorage.SMALL, MINION.add(1, 0, 0)));
        minion.addItem(new SkyBlockItem(ItemType.COBBLESTONE, 200));
        assertEquals(List.of(64, 64, 64, 8), amounts(minion));

        IslandMinionData.IslandMinion loaded = IslandMinionData.IslandMinion.deserialize(minion.serialize());
        assertEquals(minion.getStorage(), loaded.getStorage());
        assertEquals(List.of(64, 64, 64, 8), amounts(loaded));

        assertEquals(List.of(64, 64, 8), loaded.detachStorage().stream().map(ItemQuantifiable::getAmount).toList());
        assertEquals(List.of(64), amounts(loaded));
        assertTrue(loaded.isStorageFull());
    }

    @Test
    void compactorCraftsBlocks() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.CLAY, 2);
        upgrade(minion, 0, ItemType.COMPACTOR);

        collect(minion, new SkyBlockItem(ItemType.CLAY_BALL, 10));

        assertEquals(Map.of(ItemType.CLAY_BALL, 2, ItemType.CLAY, 2), contents(minion));
    }

    @Test
    void compactorNeverBlocksTheOnlySlot() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.CLAY, 1);
        upgrade(minion, 0, ItemType.COMPACTOR);

        collect(minion, new SkyBlockItem(ItemType.CLAY_BALL, 8));
        collect(minion, new SkyBlockItem(ItemType.CLAY_BALL, 60));

        assertEquals(Map.of(ItemType.CLAY_BALL, 64), contents(minion));
        assertTrue(minion.isStorageFull());
    }

    @Test
    void superCompactorCraftsEnchantedItemsThatCountAsTheirIngredients() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 2);
        upgrade(minion, 1, ItemType.SUPER_COMPACTOR_3000);

        collect(minion, new SkyBlockItem(ItemType.COBBLESTONE, 165));

        assertEquals(Map.of(ItemType.COBBLESTONE, 5, ItemType.ENCHANTED_COBBLESTONE, 1), contents(minion));
        ItemQuantifiable collected = MinionCompactor.toCollected(ItemType.ENCHANTED_COBBLESTONE, 2);
        assertEquals(ItemType.COBBLESTONE, collected.getType());
        assertEquals(320, collected.getAmount());
    }

    @Test
    void diamondSpreadingAddsDiamondsNextToTheHarvest() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 11);
        upgrade(minion, 0, ItemType.DIAMOND_SPREADING);

        for (int i = 0; i < 800; i++) collect(minion, new SkyBlockItem(ItemType.COBBLESTONE, 1));

        assertEquals(800, (int) contents(minion).get(ItemType.COBBLESTONE));
        int diamonds = contents(minion).getOrDefault(ItemType.DIAMOND, 0);
        assertTrue(diamonds > 35 && diamonds < 125, "diamonds " + diamonds);
    }

    @Test
    void lastingFuelIsUsedOnceAndReturned() {
        MinionFuelExtension fuel = new MinionFuelExtension(null, null);
        assertEquals(1, fuel.addFuel(new SkyBlockItem(ItemType.ENCHANTED_LAVA_BUCKET, 5)));
        assertEquals(0, fuel.addFuel(new SkyBlockItem(ItemType.ENCHANTED_LAVA_BUCKET, 4)));
        assertEquals(1, fuel.takeFuel().getAmount());
        assertNull(fuel.takeFuel());
    }

    @Test
    void burningFuelIsLostAndTheRestReturned() {
        MinionFuelExtension fuel = new MinionFuelExtension(null, null);
        assertEquals(10, fuel.addFuel(new SkyBlockItem(ItemType.COAL, 10)));
        assertEquals(54, fuel.addFuel(new SkyBlockItem(ItemType.COAL, 64)));
        assertEquals(63, fuel.takeFuel().getAmount());
    }

    @ParameterizedTest
    @EnumSource(value = MinionRegistry.class, names = {"COBBLESTONE", "MITHRIL", "WHEAT", "OAK", "COCOA_BEANS", "ZOMBIE", "FISHING"})
    void offlineMinionStartsFromAnEmptyField(MinionRegistry type) {
        layOut(type);
        IslandMinionData.IslandMinion minion = place(type, 11);

        MinionOfflineProduction.simulate(minion, island, NOW - 6 * HOUR, NOW);

        assertTrue(contents(minion).values().stream().mapToInt(Integer::intValue).sum() > 100, contents(minion).toString());
    }

    @Test
    void offlineRateIsOneHarvestEveryOtherAction() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 11);
        long action = minion.getMillisBetweenActions(0);
        int gaps = 24;

        MinionOfflineProduction.simulate(minion, island, NOW - action * (gaps + 600), NOW);

        assertEquals(Map.of(ItemType.COBBLESTONE, 300), contents(minion));
    }

    @Test
    void fuelOnlyHelpsWhileItLasted() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 11);
        fill(Block.COBBLESTONE);
        long start = NOW - 6 * HOUR;
        minion.getFuelExtension().fromString("CATALYST:" + start + ":1");

        MinionOfflineProduction.simulate(minion, island, start, NOW);

        long harvests = 3 * HOUR / minion.getMillisBetweenActions(0) / 2;
        assertEquals(Math.min(960, harvests * 4), (long) contents(minion).get(ItemType.COBBLESTONE));
        assertNull(minion.getFuelExtension().getItemTypePassedIn());
    }

    @Test
    void theBeaconOnlyHelpsWhileItIsPowered() {
        IslandMinionData minions = new IslandMinionData(null);
        IslandMinionData.IslandMinion minion = minions.initializeMinion(MINION, MinionRegistry.COBBLESTONE,
                new ItemAttributeMinionData.MinionData(11, 0), false);
        fill(Block.COBBLESTONE);
        long start = NOW - 6 * HOUR;
        minions.setBeacon(new IslandBeacon(5, null, start + 3 * HOUR, start + HOUR));
        assertEquals(11, minion.getSpeedPercentage(null, start));
        assertEquals(10, minion.getSpeedPercentage(null, start + HOUR));
        assertEquals(0, minion.getSpeedPercentage(null, start + 3 * HOUR));

        MinionOfflineProduction.simulate(minion, island, start, start + 4 * HOUR / 10);
        long harvests = 4 * HOUR / 10 / minion.getMillisBetweenActions(11) / 2;
        assertEquals(harvests, (long) contents(minion).get(ItemType.COBBLESTONE));
    }

    @Test
    void offlineHopperSellsEverythingThatDoesNotFit() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 1);
        fill(Block.COBBLESTONE);
        MinionShippingExtension hopper = new MinionShippingExtension(ItemType.BUDGET_HOPPER, null);
        minion.getExtensionData().setData(MinionExtensions.SHIPPING_SLOT.getSlots()[0], hopper);

        MinionOfflineProduction.simulate(minion, island, NOW - minion.getMillisBetweenActions(0) * 2 * 100_064, NOW);

        assertEquals("BUDGET_HOPPER:100000.0:50000.0", hopper.toString());
    }

    @Test
    void blockedMinionProducesNothingOffline() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COBBLESTONE, 11);
        fill(Block.COBBLESTONE);
        island.setBlock(MINION.add(1, -1, 1), Block.DIRT);

        MinionOfflineProduction.simulate(minion, island, NOW - 6 * HOUR, NOW);

        assertEquals(Map.of(), contents(minion));
    }

    @Test
    void cocoaPillarsAreThreeLogsHighAndBeansComeFirst() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.COCOA_BEANS, 1);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) island.loadChunk(x, z).join();
        MinionAction action = minion.getMinion().asSkyBlockMinion().getAction();

        action.fillGap(minion, island);
        assertEquals(1, count(Block.JUNGLE_LOG));
        action.fillGap(minion, island);
        assertEquals(1, count(Block.COCOA));

        while (action.fillGap(minion, island)) assertTrue(count(Block.JUNGLE_LOG) <= 24);
        assertEquals(24, count(Block.JUNGLE_LOG));
        assertEquals(36, count(Block.COCOA));
    }

    private int count(Block block) {
        int found = 0;
        for (int x = -3; x <= 3; x++) for (int y = -1; y <= 4; y++) for (int z = -3; z <= 3; z++) {
            if (island.getBlock(MINION.add(x, y, z)).compare(block)) found++;
        }
        return found;
    }

    private void layOut(MinionRegistry type) {
        switch (type) {
            case WHEAT, OAK -> fill(Block.DIRT);
            case FISHING -> fill(Block.WATER);
            default -> {
            }
        }
    }

    private void fill(Block block) {
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) island.loadChunk(x, z).join();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) island.setBlock(MINION.add(x, -1, z), block);
    }

    private static void collect(IslandMinionData.IslandMinion minion, SkyBlockItem item) {
        MinionAction.onMinionIteration(minion, List.of(item), null);
    }

    @Test
    void theBerberisInjectorIsLimitedToOneInFiveMinutes() {
        IslandMinionData.IslandMinion minion = place(MinionRegistry.CLAY, 2);
        BerberisInjector.onHarvest(minion, 1);
        assertEquals(Map.of(), contents(minion));

        upgrade(minion, 0, ItemType.BERBERIS_FUEL_INJECTOR);
        BerberisInjector.onHarvest(minion, 1);
        BerberisInjector.onHarvest(minion, BerberisInjector.COOLDOWN_MS);
        assertEquals(Map.of(ItemType.LUSH_BERBERIS, 1), contents(minion));
        BerberisInjector.produceOffline(minion, 2 * BerberisInjector.COOLDOWN_MS + 1);
        assertEquals(Map.of(ItemType.LUSH_BERBERIS, 3), contents(minion));
        assertTrue(MinionRegistry.WHEAT.isFarmingMinion() && !MinionRegistry.COBBLESTONE.isFarmingMinion());
    }

    private static void upgrade(IslandMinionData.IslandMinion minion, int index, ItemType type) {
        minion.getExtensionData().setData(MinionExtensions.UPGRADE_SLOT.getSlots()[index], new MinionUpgradeExtension(type, null));
    }

    private static List<Integer> amounts(IslandMinionData.IslandMinion minion) {
        return minion.getItemsInMinion().stream().map(ItemQuantifiable::getAmount).toList();
    }

    private static Map<ItemType, Integer> contents(IslandMinionData.IslandMinion minion) {
        return minion.getItemsInMinion().stream().collect(java.util.stream.Collectors.toMap(
                ItemQuantifiable::getType, ItemQuantifiable::getAmount, Integer::sum));
    }

    private static void configure(ItemType type, SkyBlockItemComponent component) {
        ConfigurableSkyBlockItem item = new ConfigurableSkyBlockItem(type.name(), type.material, List.of(), Map.of());
        item.addComponent(component, true);
        item.register();
    }

    private static IslandMinionData.IslandMinion place(MinionRegistry type, int tier) {
        return new IslandMinionData.IslandMinion(UUID.randomUUID(), MINION, type, tier, new ArrayList<>(), 0,
                NOW, null, new MinionHandler.InternalMinionTags(), new MinionExtensionData(), false);
    }
}
