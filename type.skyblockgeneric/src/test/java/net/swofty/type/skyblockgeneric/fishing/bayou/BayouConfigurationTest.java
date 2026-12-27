package net.swofty.type.skyblockgeneric.fishing.bayou;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointShipState;
import net.swofty.type.skyblockgeneric.data.regions.RegionCatalog;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingPartCategory;
import net.swofty.type.skyblockgeneric.fishing.rod.FishingRodPartService;
import net.swofty.type.skyblockgeneric.fishing.ship.FishingShipService;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.item.components.IslandStatisticsComponent;
import net.swofty.type.skyblockgeneric.region.RegionType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class BayouConfigurationTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");

    @BeforeAll
    static void loadItems() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("fishing/bayou.yml", "fishing/parts.yml", "fishing/rods.yml", "accessories/junk.yml",
                "armor/backwater.yml")) {
            for (Map<String, Object> item : entries(CONFIGURATION.resolve("items").resolve(file), "items")) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
    }

    @Test
    void everyBayouCatchExists() throws IOException {
        Map<String, Object> table = entries(CONFIGURATION.resolve("fishing/tables.yml"), "tables").stream()
                .filter(entry -> entry.get("id").equals("BAYOU_WATERS")).findFirst().orElseThrow();
        Set<Object> definitions = entries(CONFIGURATION.resolve("fishing/sea_creatures.yml"), "seaCreatures").stream()
                .map(entry -> entry.get("id")).collect(Collectors.toSet());

        for (String pool : List.of("items", "treasures", "junk")) {
            list(table, pool).forEach(entry -> assertNotNull(ItemType.valueOf((String) entry.get("itemId"))));
        }
        assertEquals(6, list(table, "seaCreatures").size());
        for (Map<String, Object> roll : list(table, "seaCreatures")) {
            String id = (String) roll.get("seaCreatureId");
            assertTrue(definitions.contains(id), id + " has no definition");
            assertTrue(SeaCreatureSpawner.canSpawn(id), id + " has no profile");
        }
    }

    @Test
    void theIslandHasARegion() {
        assertTrue(RegionCatalog.getAllRegions().stream()
                .anyMatch(region -> region.getType() == RegionType.BACKWATER_BAYOU));
    }

    @Test
    void rodPartsCanBeAppliedAndRemoved() {
        SkyBlockItem rod = new SkyBlockItem(ItemType.CHALLENGE_ROD);
        FishingRodPartComponent line = new SkyBlockItem(ItemType.SPEEDY_LINE).getComponent(FishingRodPartComponent.class);

        assertTrue(FishingRodPartService.supportsParts(rod));
        assertFalse(FishingRodPartService.supportsParts(new SkyBlockItem(ItemType.DIRT_ROD)));
        assertFalse(FishingRodPartService.supportsParts(new SkyBlockItem(ItemType.SPEEDY_LINE)));

        FishingRodPartService.applyPart(rod, line);
        SkyBlockItem reloaded = new SkyBlockItem(rod.getItemStack());
        assertEquals("SPEEDY_LINE", FishingRodPartService.getPart(reloaded, FishingPartCategory.LINE).getItemId());
        assertEquals(10, FishingRodPartService.getStatistics(reloaded).getOverall(ItemStatistic.FISHING_SPEED));

        FishingRodPartService.removePart(reloaded, FishingPartCategory.LINE);
        assertNull(FishingRodPartService.getPart(reloaded, FishingPartCategory.LINE));
    }

    @Test
    void bronzeShipPartsGrantFishingWisdom() {
        DatapointShipState.ShipState ship = new DatapointShipState.ShipState();
        assertEquals(0, FishingShipService.getStatistics(ship).getOverall(ItemStatistic.FISHING_WISDOM));
        ship.setEngine("BRONZE_SHIP_ENGINE");
        ship.setHelm("BRONZE_SHIP_HELM");
        ship.setHull("BRONZE_SHIP_HULL");
        assertEquals(1.5, FishingShipService.getStatistics(ship).getOverall(ItemStatistic.FISHING_WISDOM));
    }

    @Test
    void junkAccessoriesCarryTheirIslandBonus() {
        assertEquals(7.5, new SkyBlockItem(ItemType.JUNK_ARTIFACT).getComponent(IslandStatisticsComponent.class)
                .getStatistics().getOverall(ItemStatistic.TREASURE_CHANCE));
    }

    @Test
    void upgradesKeepModifiersButNotIdentity() {
        SkyBlockItem ring = new SkyBlockItem(ItemType.JUNK_RING);
        ring.getAttributeHandler().setRecombobulated(true);
        SkyBlockItem artifact = new SkyBlockItem(ItemType.JUNK_ARTIFACT);

        artifact.copyModifiersFrom(ring);

        assertTrue(artifact.getAttributeHandler().isRecombobulated());
        assertEquals(ItemType.JUNK_ARTIFACT, artifact.getAttributeHandler().getPotentialType());
        assertEquals(ItemType.JUNK_ARTIFACT.rarity, artifact.getAttributeHandler().getRarity());
    }

    @Test
    void everyTaskBelongsToExactlyOneChapter() {
        List<BayouTask> tasks = Arrays.stream(BayouChapter.values()).flatMap(chapter -> chapter.getTasks().stream()).toList();
        assertEquals(38, tasks.size());
        assertEquals(Set.of(BayouTask.values()), new HashSet<>(tasks));
    }

    @Test
    void boxOfJunkHoldsFivePieces() {
        for (int i = 0; i < 50; i++) {
            Map<ItemType, Integer> contents = BoxOfJunk.roll();
            assertEquals(5, contents.values().stream().mapToInt(Integer::intValue).sum());
            assertTrue(Set.of(ItemType.RUSTY_COIN, ItemType.BUSTED_BELT_BUCKLE, ItemType.OLD_LEATHER_BOOT)
                    .containsAll(contents.keySet()));
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> entries(Path file, String key) throws IOException {
        return list(YamlFileUtils.loadYaml(file.toFile()), key);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Map<String, Object> root, String key) {
        return (List<Map<String, Object>>) root.get(key);
    }
}
