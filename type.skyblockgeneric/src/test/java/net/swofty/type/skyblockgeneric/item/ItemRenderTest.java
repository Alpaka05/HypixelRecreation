package net.swofty.type.skyblockgeneric.item;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.components.FishingRodMetadataComponent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemRenderTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    @SuppressWarnings("unchecked")
    void fishingRodsHaveTheirConfiguredName() throws Exception {
        int rods = 0;
        for (var file : YamlFileUtils.getYamlFiles(Path.of("..", "configuration", "skyblock", "items", "fishing").toFile())) {
            for (Map<String, Object> config : (List<Map<String, Object>>) YamlFileUtils.loadYaml(file).get("items")) {
                if (!ItemConfigParser.parseItem(config).hasComponent(FishingRodMetadataComponent.class)
                        || config.get("name") == null) continue;
                rods++;
                String id = String.valueOf(config.get("id"));
                assertEquals(config.get("name"), new SkyBlockItem(ItemType.valueOf(id)).getDisplayName(), id);
            }
        }
        assertTrue(rods > 0);
    }
}
