package net.swofty.type.skyblockgeneric.accessory;

import net.swofty.commons.ServerType;
import java.lang.reflect.Proxy;
import net.swofty.type.generic.HypixelTypeLoader;
import net.swofty.type.generic.HypixelConst;
import net.minestom.server.MinecraftServer;
import net.minestom.server.instance.Instance;
import net.minestom.server.item.ItemStack;
import net.swofty.type.skyblockgeneric.item.components.InteractableComponent;
import net.swofty.type.skyblockgeneric.item.handlers.accessory.AccessoryToggle;
import net.swofty.type.skyblockgeneric.item.upgrade.ItemModifier;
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
import net.swofty.type.skyblockgeneric.data.SkyBlockDataHandler;
import net.swofty.type.skyblockgeneric.data.SkyBlockDomain;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryBag;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointAccessoryPowers;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.LoreUpdateComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static net.swofty.type.skyblockgeneric.accessory.AccessoryBagService.PlaceResult.*;
import static org.junit.jupiter.api.Assertions.*;

class AccessoryPowerTest {
    private TestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        HypixelConst.setTypeLoader((HypixelTypeLoader) Proxy.newProxyInstance(AccessoryPowerTest.class.getClassLoader(),
                new Class<?>[]{HypixelTypeLoader.class},
                (_, method, _) -> method.getName().equals("getType") ? ServerType.SKYBLOCK_HUB : null));
        AccessoryRegistry.load(new File("../configuration/skyblock/accessories.yml"));
        List<File> files = new ArrayList<>(YamlFileUtils.getYamlFiles(new File("../configuration/skyblock/items/accessories")));
        files.add(new File("../configuration/skyblock/items/power_stones.yml"));
        for (File file : files) {
            for (Map<String, Object> item : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items")) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
    }

    @BeforeEach
    void createPlayer() {
        player = new TestPlayer();
        PlayerDataService.store(SkyBlockDomain.KEY, player.getUuid(),
                SkyBlockDataHandler.initUserWithDefaultData(player.getUuid(), UUID.randomUUID()));
        // Without an owner they are not written through to the database
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_BAG, DatapointAccessoryBag.class).setUser(null);
        player.getSkyblockDataHandler().get(SkyBlockDataHandler.Data.ACCESSORY_POWERS, DatapointAccessoryPowers.class).setUser(null);
    }

    @AfterEach
    void cleanup() {
        PlayerDataService.evict(SkyBlockDomain.KEY, player.getUuid());
        player.remove();
    }

    @Test
    void everyRarityIsWorthItsAccessoryPower() {
        assertEquals(List.of(3, 5, 8, 12, 16, 22, 28, 0, 0), List.of(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE,
                Rarity.EPIC, Rarity.LEGENDARY, Rarity.MYTHIC, Rarity.DIVINE, Rarity.SPECIAL, Rarity.VERY_SPECIAL)
                .stream().map(AccessoryPower::of).toList());
    }

    @Test
    void onlyTheHighestTierAndOneCopyCount() {
        List<SkyBlockItem> accessories = List.of(accessory(ItemType.SPEED_TALISMAN), accessory(ItemType.SPEED_ARTIFACT),
                accessory(ItemType.SPEED_ARTIFACT), accessory(ItemType.SPEED_RING), accessory(ItemType.FEATHER_TALISMAN));

        assertEquals(8 + 3, AccessoryPower.total(accessories, 0, false));
    }

    @Test
    void theRecombobulatedCopyCountsWithItsRaisedRarity() {
        SkyBlockItem recombobulated = accessory(ItemType.SPEED_ARTIFACT);
        recombobulated.getAttributeHandler().setRecombobulated(true);

        assertEquals(12, AccessoryPower.total(List.of(accessory(ItemType.SPEED_ARTIFACT), recombobulated,
                accessory(ItemType.SPEED_ARTIFACT)), 0, false));
    }

    @Test
    void abicasesGainPowerFromContactsAndDungeonAccessoriesInsideDungeons() {
        SkyBlockItem abicase = accessory(ItemType.REZAR_ABICASE);
        int base = AccessoryPower.of(abicase);
        assertEquals(base + 42, AccessoryPower.total(List.of(abicase, accessory(ItemType.SUMSUNG_GG_ABICASE)), 85, false));

        SkyBlockItem skull = accessory(ItemType.MASTER_SKULL_TIER_1);
        assertEquals(AccessoryPower.of(skull) * 2, AccessoryPower.total(List.of(skull), 0, true));
        assertEquals(AccessoryPower.of(skull), AccessoryPower.total(List.of(skull), 0, false));
    }

    @Test
    void hegemonyIsConfiguredToCountTwice() throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(new File("../configuration/skyblock/accessories.yml"));
        Map<?, ?> multipliers = (Map<?, ?>) root.get("power_multipliers");
        assertEquals(2, multipliers.get("HEGEMONY_ARTIFACT"));
        assertEquals(0, multipliers.get("CRUX_TALISMAN_7"), "accessories of the Rift give no power outside of it");
    }

    @Test
    void onlyTheBagGrantsPowerButBothPlacesGrantStatistics() {
        player.getInventory().setItemStack(3, accessory(ItemType.SPEED_ARTIFACT).getItemStack());
        player.getAccessoryBag().add(accessory(ItemType.SPEED_RING));
        assertEquals(5, player.getMagicalPower());

        player.getStatistics().updateAccessoryStatistics();
        double artifact = accessory(ItemType.SPEED_ARTIFACT).getAttributeHandler().getStatistics().getOverall(ItemStatistic.SPEED);
        assertTrue(artifact > 0);
        assertEquals(artifact, player.getStatistics().getAccessoryStatistics().getOverall(ItemStatistic.SPEED), 0.001);
    }

    @Test
    void selectedPowerAndTuningReachTheStatistics() {
        fillBagWithUniqueAccessories(30);
        int power = player.getMagicalPower();
        int points = power / 10;
        assertTrue(points > 5);
        double without = strength();

        AccessoryBagService.learn(player, BagPower.BLOODY);
        assertEquals(BagPower.BLOODY, player.getAccessoryPowers().getSelected());
        double bloody = BagPower.BLOODY.statistics(power).getBase(ItemStatistic.STRENGTH);
        assertEquals(without + bloody, strength(), 0.001);

        player.getAccessoryPowers().setTuning(Map.of(TuningStat.STRENGTH, 5));
        AccessoryBagService.savePowers(player);
        assertEquals(without + bloody + 5, strength(), 0.001);

        player.getAccessoryPowers().setTuning(Map.of(TuningStat.STRENGTH, points + 100));
        AccessoryBagService.savePowers(player);
        assertEquals(without + bloody + points, strength(), 0.001);
    }

    @Test
    void everyEnrichedAccessoryThatCountsGivesOneTuningPoint() {
        SkyBlockItem relic = accessory(ItemType.SPEED_RELIC);
        ItemModifier.CRITICAL_DAMAGE_ENRICHMENT.applyTo(relic);
        SkyBlockItem copy = accessory(ItemType.SPEED_RELIC);
        ItemModifier.ACCESSORY_ENRICHMENT.applyTo(copy);
        player.getAccessoryBag().add(relic);
        player.getAccessoryBag().add(copy);

        assertEquals(player.getMagicalPower() / 10 + 1, player.getTuningPoints());
        assertTrue(ItemModifier.statisticsOf(relic).toString().isEmpty());
        player.getAccessoryPowers().setTuning(Map.of(TuningStat.STRENGTH, 50));
        assertEquals(player.getTuningPoints(), strength(), 0.001);
    }

    @Test
    void togglingInTheBagKeepsTheHandAndSurvivesSaving() {
        SkyBlockItem talisman = accessory(ItemType.GRAVITY_TALISMAN);
        player.getAccessoryBag().setInSlot(4, talisman);
        player.setItemInMainHand(ItemStack.of(Material.STONE));
        boolean before = AccessoryToggle.isEnabled(talisman);

        talisman.getComponent(InteractableComponent.class).getBagHandler().accept(player, 4);

        assertEquals(!before, AccessoryToggle.isEnabled(player.getAccessoryBag().getInSlot(4)));
        assertEquals(Material.STONE, player.getItemInMainHand().material());
        assertEquals(!before, AccessoryToggle.isEnabled(DatapointAccessoryBag.serializer.deserialize(
                DatapointAccessoryBag.serializer.serialize(player.getAccessoryBag())).getInSlot(4)));
    }

    @Test
    void placingFillsTheBagUpgradesInPlaceAndRefusesTheRest() {
        put(0, ItemType.SPEED_TALISMAN);
        put(1, ItemType.SPEED_RING);
        put(2, ItemType.SPEED_TALISMAN);
        put(3, ItemType.FEATHER_TALISMAN);
        player.getInventory().setItemStack(4, new SkyBlockItem(ItemType.DIRT).getItemStack());

        assertEquals(PLACED, AccessoryBagService.placeFromInventory(player, 0, 1));
        assertEquals(PLACED, AccessoryBagService.placeFromInventory(player, 1, 1));
        assertEquals(List.of(ItemType.SPEED_RING), bagTypes());
        assertEquals(2, player.countItem(ItemType.SPEED_TALISMAN));
        assertEquals(0, player.countItem(ItemType.SPEED_RING));

        assertEquals(BETTER_ONE_IN_BAG, AccessoryBagService.placeFromInventory(player, 2, 1));
        assertEquals(BAG_FULL, AccessoryBagService.placeFromInventory(player, 3, 1));
        assertEquals(NOT_AN_ACCESSORY, AccessoryBagService.placeFromInventory(player, 4, 1));
        assertEquals(PLACED, AccessoryBagService.placeFromInventory(player, 3, 2));
        assertEquals(2, bagTypes().size());

        assertTrue(AccessoryBagService.takeOut(player, 0));
        assertEquals(1, player.countItem(ItemType.SPEED_RING));
        assertEquals(List.of(ItemType.FEATHER_TALISMAN), bagTypes());
    }

    @Test
    void bagAndPowersSurviveSavingAndOldBagsStillLoad() {
        DatapointAccessoryBag.PlayerAccessoryBag bag = player.getAccessoryBag();
        bag.add(accessory(ItemType.SPEED_RING));
        bag.addDiscoveredAccessory(ItemType.SPEED_RING);
        DatapointAccessoryBag.PlayerAccessoryBag loaded = DatapointAccessoryBag.serializer
                .deserialize(DatapointAccessoryBag.serializer.serialize(bag));
        assertEquals(5, AccessoryPower.total(loaded.getAllAccessories(), 0, false));
        assertTrue(loaded.hasDiscoveredAccessory(ItemType.SPEED_RING));

        assertTrue(DatapointAccessoryBag.serializer.deserialize("{\"discoveredAccessories\":\"{\\\"empty\\\":false}\"}")
                .getAllAccessories().isEmpty());

        DatapointAccessoryPowers.AccessoryPowers powers = player.getAccessoryPowers();
        powers.getLearned().add(BagPower.BLOODY);
        powers.setSelected(BagPower.BLOODY);
        powers.setTuning(Map.of(TuningStat.CRIT_DAMAGE, 7));
        powers.getTemplates().put(2, Map.of(TuningStat.HEALTH, 3));
        powers.setJacobusUpgrades(4);
        DatapointAccessoryPowers datapoint = new DatapointAccessoryPowers("accessory_powers", powers);
        DatapointAccessoryPowers restored = new DatapointAccessoryPowers("accessory_powers");
        restored.deserializeValue(datapoint.getSerializedValue());
        assertEquals(BagPower.BLOODY, restored.getValue().getSelected());
        assertEquals(powers.getLearned(), restored.getValue().getLearned());
        assertEquals(Map.of(TuningStat.CRIT_DAMAGE, 7), restored.getValue().getTuning());
        assertEquals(Map.of(1, Map.of(), 2, Map.of(TuningStat.HEALTH, 3)), restored.getValue().getTemplates());
        assertEquals(4, restored.getValue().getJacobusUpgrades());
    }

    @Test
    void nineIdenticalStonesTeachAPower() {
        List<SkyBlockItem> stones = new ArrayList<>();
        for (int i = 0; i < 9; i++) stones.add(new SkyBlockItem(ItemType.ACACIA_BIRDHOUSE));
        assertEquals(BagPower.FORCEFUL, BagPower.fromStones(stones));

        stones.set(4, new SkyBlockItem(ItemType.OBSIDIAN_TABLET));
        assertNull(BagPower.fromStones(stones));
        stones.set(4, new SkyBlockItem(ItemStack.AIR));
        assertNull(BagPower.fromStones(stones));
    }

    @Test
    void powerStonesDescribeThePowerTheyUnlock() {
        SkyBlockItem stone = new SkyBlockItem(ItemType.ACACIA_BIRDHOUSE);
        List<String> lore = stone.getComponent(LoreUpdateComponent.class).getHandler().loreGenerator().apply(stone, null);

        assertEquals("""
                Combine x9 of this item at the
                Thaumaturgist in the Hub to unlock the
                Forceful power.

                At 250 Accessory Power:
                +16.2 Health
                +173.56 Strength
                +46.28 Crit Damage

                Unique Power Bonus:
                +4 Ferocity

                ❣ Requires Combat Skill 20.""",
                lore.stream().map(line -> Text.parse(line).plain()).collect(Collectors.joining("\n")));
    }

    @Test
    void jacobusAsksThePricesOfTheWiki() {
        assertEquals(List.of(100_000L, 250_000L, 500_000L, 1_000_000L, 1_500_000L),
                IntStream.range(0, 5).mapToObj(AccessoryBagService::jacobusCost).toList());
        assertEquals(875_350_000L, IntStream.range(0, AccessoryBagService.MAX_JACOBUS_UPGRADES)
                .mapToLong(AccessoryBagService::jacobusCost).sum());
    }

    private void fillBagWithUniqueAccessories(int amount) {
        Arrays.stream(ItemType.values()).filter(type -> AccessoryPower.isAccessory(new SkyBlockItem(type)))
                .collect(Collectors.toMap(type -> AccessoryRegistry.tierOf(type).family(), type -> type, (first, _) -> first))
                .values().stream().limit(amount).forEach(type -> player.getAccessoryBag().add(accessory(type)));
        assertEquals(amount, player.getAccessoryBag().getUniqueAccessories().size());
    }

    private double strength() {
        player.getStatistics().updateAccessoryStatistics();
        return player.getStatistics().getAccessoryStatistics().getBase(ItemStatistic.STRENGTH);
    }

    private void put(int slot, ItemType type) {
        player.getInventory().setItemStack(slot, accessory(type).getItemStack());
    }

    private List<ItemType> bagTypes() {
        return player.getAccessoryBag().getAllAccessories().stream()
                .map(item -> item.getAttributeHandler().getPotentialType()).toList();
    }

    private static SkyBlockItem accessory(ItemType type) {
        SkyBlockItem item = new SkyBlockItem(type);
        assertTrue(AccessoryPower.isAccessory(item), type.name());
        return item;
    }

    private static final class TestPlayer extends SkyBlockPlayer {
        private final Instance testInstance = MinecraftServer.getInstanceManager().createInstanceContainer();

        private TestPlayer() {
            super(new GameProfile(UUID.randomUUID(), "AccessoryTest"), new PlayerConnection() {
                @Override
                public void sendPacket(@NotNull SendablePacket packet) {
                }

                @Override
                public @NotNull SocketAddress getRemoteAddress() {
                    return new InetSocketAddress(0);
                }
            });
        }

        /** The lore an item is given on the way needs the loaded collections. */
        @Override
        public void addAndUpdateItem(SkyBlockItem item) {
            getInventory().addItemStack(item.getItemStack());
        }

        @Override
        public Instance getInstance() {
            return testInstance;
        }
    }
}
