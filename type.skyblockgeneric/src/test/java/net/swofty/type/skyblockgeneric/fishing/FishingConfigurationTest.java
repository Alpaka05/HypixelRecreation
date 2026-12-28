package net.swofty.type.skyblockgeneric.fishing;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.ServerType;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.SeaCreatureSpawner;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.seacreature.WaterSeaCreatures;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FishingConfigurationTest {
    private static final Path CONFIGURATION = Path.of("..", "configuration", "skyblock");

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @ValueSource(strings = {"baits", "parts", "rods", "equipment", "sea_creature_drops", "festival"})
    void fishingItemsParse(String file) throws IOException {
        for (Map<String, Object> item : entries("items/fishing/" + file + ".yml", "items")) {
            assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
        }
    }

    @Test
    void waterCreaturesAreDefinedSpawnableAndCatchable() throws IOException {
        Set<String> defined = new HashSet<>();
        Set<String> catchable = new HashSet<>();
        for (Map<String, Object> creature : entries("fishing/sea_creatures.yml", "seaCreatures")) {
            String id = (String) creature.get("id");
            defined.add(id);
            if (creature.containsKey("weight") || creature.containsKey("fixedChance")) catchable.add(id);
            if (((List<?>) creature.get("tags")).contains("WATER")) assertTrue(SeaCreatureSpawner.canSpawn(id), id);
        }
        for (Map<String, Object> table : entries("fishing/tables.yml", "tables")) {
            for (Map<String, Object> roll : list(table.get("seaCreatures"))) catchable.add((String) roll.get("seaCreatureId"));
        }

        WaterSeaCreatures.ALL.forEach(profile -> {
            assertTrue(defined.contains(profile.id()), profile.id() + " has no definition");
            assertTrue(catchable.contains(profile.id()), profile.id() + " cannot be caught");
            assertNotNull(profile.catchMessage(), profile.id());
        });
    }

    @Test
    void tablesNameExistingItemsAndServers() throws IOException {
        for (Map<String, Object> table : entries("fishing/tables.yml", "tables")) {
            for (String pool : List.of("items", "treasures", "junk")) {
                for (Map<String, Object> entry : list(table.get(pool))) {
                    assertNotNull(ItemType.get((String) entry.get("itemId")), entry.get("itemId") + " in " + table.get("id"));
                }
            }
            if (table.get("servers") instanceof List<?> servers) {
                servers.forEach(server -> assertDoesNotThrow(() -> ServerType.valueOf((String) server)));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> entries(String file, String key) throws IOException {
        return (List<Map<String, Object>>) YamlFileUtils.loadYaml(CONFIGURATION.resolve(file).toFile()).get(key);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> list(Object value) {
        return value == null ? List.of() : (List<Map<String, Object>>) value;
    }
}
