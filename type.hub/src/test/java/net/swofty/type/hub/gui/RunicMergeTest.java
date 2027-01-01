package net.swofty.type.hub.gui;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RunicMergeTest {
    private final GUIRunicPedestal.RuneWithItemRunicMerge merge = new GUIRunicPedestal.RuneWithItemRunicMerge();

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void loadItems() throws Exception {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("runes", "weapons", "vanilla/items/tools/hoes")) {
            ((List<Map<String, Object>>) YamlFileUtils.loadYaml(
                    new File("../configuration/skyblock/items/" + file + ".yml")).get("items")).forEach(ItemConfigParser::parseItem);
        }
    }

    @Test
    void runesOnlyGoOnTheirKindOfItem() {
        SkyBlockItem lavatears = new SkyBlockItem(ItemType.LAVATEARS_RUNE);
        SkyBlockItem fieryBurst = new SkyBlockItem(ItemType.FIERY_BURST_RUNE);
        SkyBlockItem bow = new SkyBlockItem(ItemType.JUJU_SHORTBOW);
        SkyBlockItem hoe = new SkyBlockItem(ItemType.DIAMOND_HOE);

        assertTrue(merge.isValidType(bow, lavatears));
        assertTrue(merge.isValidType(lavatears, bow));
        assertFalse(merge.isValidType(hoe, lavatears));
        assertTrue(merge.isValidType(hoe, fieryBurst));
        assertFalse(merge.isValidType(bow, fieryBurst));
        assertTrue(merge.isValidType(bow, new SkyBlockItem(ItemType.BLOOD_RUNE)));
        assertEquals(25, merge.requiredLevel(bow, lavatears));
        assertEquals(ItemType.LAVATEARS_RUNE, merge.merge(bow, lavatears).getAttributeHandler().getRuneData().getRuneType());
    }
}
