package net.swofty.type.skyblockgeneric.potion;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuffItemsLoadTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @ValueSource(strings = {"brewing", "potions", "communitycenter/communitycenter", "miscellaneous/cake", "mining/vanilla", "compactedItems", "combat/deployables", "combat/drops", "combat/blaze_slayer"})
    @SuppressWarnings("unchecked")
    void everyConfiguredItemLoads(String family) throws Exception {
        Map<String, Object> data = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/" + family + ".yml"));
        List<String> missing = new ArrayList<>();
        for (Map<String, Object> item : (List<Map<String, Object>>) data.get("items")) {
            ItemConfigParser.parseItem(item);
            if (ConfigurableSkyBlockItem.getFromID((String) item.get("id")) == null) missing.add((String) item.get("id"));
        }
        assertEquals(List.of(), missing);
    }
}
