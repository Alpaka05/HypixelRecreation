package net.swofty.type.skyblockgeneric.minion;

import net.minestom.server.MinecraftServer;
import net.minestom.server.coordinate.Pos;
import net.minestom.server.instance.InstanceContainer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.MinionComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.minion.extension.MinionExtensionData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InfernoMinionTest {
    private static final long DAY = Duration.ofDays(1).toMillis();
    private static final int HARVESTS = 20_000;

    @BeforeAll
    static void initialize() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (Map<String, Object> item : items("combat/inferno_minion.yml")) {
            ConfigurableSkyBlockItem parsed = ItemConfigParser.parseItem(item);
            if (parsed != null) parsed.register();
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(String file) throws IOException {
        return (List<Map<String, Object>>) YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + file)).get("items");
    }

    @Test
    void fuelMultipliesTheSpeedOfRisingCelsius() {
        IslandMinionData.IslandMinion minion = place(1);
        assertEquals(18, minion.getSpeedPercentage(null, 0));
        assertEquals(118 * 11 - 100, minion.getSpeedPercentage(ItemType.INFERNO_FUEL_BLAZE_ROD, 0));
        assertEquals(118 * 21 - 100, minion.getSpeedPercentage(ItemType.INFERNO_HYPERGOLIC_BLAZE_ROD, 0));
    }

    @Test
    void theFuelDecidesWhatIsProduced() {
        assertEquals(Map.of(ItemType.CRUDE_GABAGOOL, 1), roll(place(1), null));

        int specialty = 0;
        for (int i = 0; i < HARVESTS; i++) {
            Map<ItemType, Integer> drops = roll(place(1), ItemType.INFERNO_FUEL_NETHER_STALK);
            assertEquals(1, drops.size());
            Integer wart = drops.get(ItemType.NETHER_WART);
            if (wart == null) continue;
            assertTrue(wart >= 3 && wart <= 7);
            specialty++;
        }
        assertEquals(0.8, specialty / (double) HARVESTS, 0.03);
    }

    @Test
    void onlyHypergolicFuelProducesChiliPeppers() {
        int peppers = 0;
        for (int i = 0; i < HARVESTS; i++) {
            peppers += roll(place(1), ItemType.INFERNO_HYPERGOLIC_CRUDE_GABAGOOL).getOrDefault(ItemType.CHILI_PEPPER, 0);
        }
        assertEquals(HARVESTS / 156D, peppers, 60);
    }

    @Test
    void burntHypergolicFuelLeavesCeramicsBehind() {
        IslandMinionData.IslandMinion minion = place(1);
        minion.getFuelExtension().addFuel(new SkyBlockItem(ItemType.INFERNO_HYPERGOLIC_BLAZE_ROD, 2));
        minion.collectCeramics();
        assertTrue(minion.getItemsInMinion().isEmpty());

        minion.getFuelExtension().refresh(System.currentTimeMillis() + 2 * DAY + 1000);
        minion.collectCeramics();
        minion.collectCeramics();

        assertEquals(1, minion.getItemsInMinion().size());
        assertEquals(ItemType.HYPERGOLIC_IONIZED_CERAMICS, minion.getItemsInMinion().getFirst().getType());
        assertEquals(2, minion.getItemsInMinion().getFirst().getAmount());
    }

    @Test
    void aDayOfflineProducesAsMuchAsADayOnline() {
        InstanceContainer island = MinecraftServer.getInstanceManager().createInstanceContainer();
        IslandMinionData.IslandMinion minion = place(11);
        minion.getFuelExtension().addFuel(new SkyBlockItem(ItemType.INFERNO_FUEL_CRUDE_GABAGOOL, 1));
        long now = System.currentTimeMillis();

        MinionOfflineProduction.simulate(minion, island, now, now + DAY);

        double secondsPerAction = 697 / (1.18 * 11);
        assertEquals(DAY / 1000D / secondsPerAction / 2, minion.getGeneratedItems(), 5);
    }

    @Test
    void everyTierHasItsOwnRecipe() throws IOException {
        Map<String, Object> config = items("minions.yml").stream()
                .filter(item -> "INFERNO_MINION".equals(item.get("id"))).findFirst().orElseThrow();
        ConfigurableSkyBlockItem parsed = ItemConfigParser.parseItem(config);
        parsed.register();
        SkyBlockItem item = new SkyBlockItem(ItemType.INFERNO_MINION);
        assertTrue(item.hasComponent(MinionComponent.class));
        assertEquals(11, item.getComponent(CraftableComponent.class).getRecipes().size());
    }

    private static Map<ItemType, Integer> roll(IslandMinionData.IslandMinion minion, ItemType fuel) {
        return minion.getMinion().asSkyBlockMinion().getAction().rollDrops(minion, fuel, 0);
    }

    private static IslandMinionData.IslandMinion place(int tier) {
        return new IslandMinionData.IslandMinion(UUID.randomUUID(), new Pos(8, 42, 8), MinionRegistry.INFERNO, tier,
                new ArrayList<>(), 0, System.currentTimeMillis(), null, new MinionHandler.InternalMinionTags(),
                new MinionExtensionData(), false);
    }
}
