package net.swofty.type.skyblockgeneric.item;

import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.PlaceEventComponent;
import net.swofty.type.skyblockgeneric.item.handlers.place.PlaceEventRegistry;
import net.swofty.type.skyblockgeneric.minion.MinionStorage;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinionItemConfigTest {

    @BeforeAll
    static void initialize() {
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @ValueSource(strings = {"minionstorage", "upgrade", "fuel", "shipping"})
    void minionItemsParse(String file) throws Exception {
        for (Map<String, Object> item : items(file)) {
            assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
        }
    }

    @ParameterizedTest
    @EnumSource(MinionStorage.class)
    void everyStorageCanBePlacedAndCrafted(MinionStorage storage) throws Exception {
        Map<String, Object> config = items("minionstorage").stream()
                .filter(item -> item.get("id").equals(storage.getItemType().name())).findFirst().orElseThrow();
        ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(config);

        assertTrue(item.hasComponent(PlaceEventComponent.class));
        assertNotNull(PlaceEventRegistry.getHandler("minion_storage"));
        assertEquals(storage, MinionStorage.fromItemType(storage.getItemType()));
        assertEquals(1, item.getComponent(CraftableComponent.class).getRecipes().size());
        assertTrue(String.valueOf(config.get("lore")).contains(">" + storage.getSlots() + " "));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(String file) throws Exception {
        return (List<Map<String, Object>>) YamlFileUtils.loadYaml(Path.of("..", "configuration", "skyblock", "items",
                "miscellaneous", file + ".yml").toFile()).get("items");
    }
}
