package net.swofty.type.skyblockgeneric.gems;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.CustomDropComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneComponent;
import net.swofty.type.skyblockgeneric.item.components.GemstoneImplComponent;
import net.swofty.type.skyblockgeneric.region.mining.MineableBlock;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GemstoneConfigTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @EnumSource(Gemstone.class)
    void everyQualityIsAnItemThatRaisesItsStatistic(Gemstone gemstone) throws IOException {
        for (GemRarity quality : GemRarity.values()) {
            ItemType type = gemstone.getItem().get(quality.ordinal());
            ConfigurableSkyBlockItem gem = item("mining/" + quality.name().toLowerCase() + ".yml", type.name());

            assertEquals(gemstone, gem.getComponent(GemstoneImplComponent.class).getGemstone());
            assertEquals(quality, gem.getComponent(GemstoneImplComponent.class).getGemRarity());
            assertTrue(GemStats.getFromGemstoneAndRarity(gemstone, quality).getFromRarity(Rarity.LEGENDARY) > 0);
            boolean craftable = quality != GemRarity.ROUGH && quality != GemRarity.PERFECT;
            assertEquals(craftable, gem.hasComponent(CraftableComponent.class), type.name());
        }
        assertNotNull(gemstone.getCorrespondingStatistic());
    }

    @Test
    void everyConfiguredSlotCanBeParsed() throws IOException {
        int items = 0;
        try (Stream<Path> files = Files.walk(ITEMS)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".yml")).toList()) {
                for (Map<String, Object> config : configs(file)) {
                    if (!(config.get("components") instanceof List<?> components)) continue;
                    List<?> slots = components.stream()
                            .filter(component -> component instanceof Map<?, ?> map && "GEMSTONE".equals(map.get("id")))
                            .toList();
                    if (slots.isEmpty()) continue;
                    assertEquals(1, slots.size(), config.get("id") + " has more than one slot component");

                    ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(Map.of("id", config.get("id"),
                            "material", "STICK", "rarity", "COMMON", "components", slots));
                    assertFalse(item.getComponent(GemstoneComponent.class).getSlots().isEmpty(), config.get("id").toString());
                    items++;
                }
            }
        }
        assertTrue(items > 350, items + " items with gemstone slots");
    }

    @Test
    void slotsWithoutAPriceAreFree() throws IOException {
        GemstoneComponent slots = item("weapons.yml", "ASPECT_OF_THE_END").getComponent(GemstoneComponent.class);
        assertEquals(0, slots.getSlots().getFirst().unlockPrice());
        assertTrue(slots.getSlots().getFirst().itemRequirements().isEmpty());
    }

    @ParameterizedTest
    @EnumSource(MineableBlock.class)
    void everyGemstoneVeinDropsItsGemstone(MineableBlock block) throws IOException {
        if (!block.isGemstone()) return;
        String file = block.name().endsWith("_SHARD") ? "glassPanes.yml" : "glass.yml";
        String material = block.getMaterial().key().value().toUpperCase();

        CustomDropComponent.Drop drop = item("vanilla/blocks/" + file, material)
                .getComponent(CustomDropComponent.class).getRules().getFirst().drops().getFirst();

        assertEquals("ROUGH_" + block.name().split("_")[1] + "_GEM", drop.item().name());
        assertEquals("3-5", drop.amount());
    }

    private static ConfigurableSkyBlockItem item(String file, String id) throws IOException {
        return ItemConfigParser.parseItem(configs(ITEMS.resolve(file)).stream()
                .filter(entry -> id.equals(entry.get("id")))
                .findFirst().orElseThrow());
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> configs(Path file) throws IOException {
        Object items = YamlFileUtils.loadYaml(file.toFile()).get("items");
        return items == null ? List.of() : (List<Map<String, Object>>) items;
    }
}
