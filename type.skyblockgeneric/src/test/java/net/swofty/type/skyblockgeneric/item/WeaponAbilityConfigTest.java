package net.swofty.type.skyblockgeneric.item;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.BowComponent;
import net.swofty.type.skyblockgeneric.item.components.ShortBowComponent;
import net.swofty.type.skyblockgeneric.item.components.StandardItemComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponAbilityConfigTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");
    private static final Map<String, ConfigurableSkyBlockItem> WEAPONS = new LinkedHashMap<>();

    @BeforeAll
    static void parseWeapons() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("weapons.yml", "vanilla/items/tools/range.yml", "miscellaneous/miscellaneous.yml")) {
            for (Map<String, Object> config : items(ITEMS.resolve(file).toFile())) {
                ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(config);
                assertNotNull(item, String.valueOf(config.get("id")));
                WEAPONS.put(item.getId(), item);
            }
        }
    }

    @Test
    void everyConfiguredAbilityIsRegistered() {
        for (ConfigurableSkyBlockItem item : WEAPONS.values()) {
            if (!item.hasComponent(AbilityComponent.class)) continue;
            for (String ability : item.getComponent(AbilityComponent.class).getAbilityIds()) {
                assertNotNull(AbilityRegistry.getAbility(ability), item.getId() + " uses unknown ability " + ability);
            }
        }
    }

    @Test
    void everyBowKnowsHowToShoot() {
        int bows = 0;
        for (ConfigurableSkyBlockItem item : WEAPONS.values()) {
            if (!item.hasComponent(StandardItemComponent.class)
                    || item.getComponent(StandardItemComponent.class).getType() != StandardItemComponent.StandardItemType.BOW) continue;
            BowComponent bow = item.hasComponent(ShortBowComponent.class)
                    ? item.getComponent(ShortBowComponent.class) : item.getComponent(BowComponent.class);
            assertNotNull(bow.getShootHandler(), item.getId());
            bows++;
        }
        assertTrue(bows > 20);
    }

    @Test
    void shortbowsShootInstantly() {
        for (String id : List.of("ARTISANAL_SHORTBOW", "JUJU_SHORTBOW", "DRAGON_SHORTBOW")) {
            assertFalse(WEAPONS.get(id).getComponent(ShortBowComponent.class).isShouldBeArrow(), id);
        }
    }

    @Test
    void noBowIsDefinedInTwoFiles() throws IOException {
        Set<String> seen = new HashSet<>();
        for (File file : YamlFileUtils.getYamlFiles(ITEMS.toFile())) {
            for (Map<String, Object> config : items(file)) {
                if (!"BOW".equalsIgnoreCase(String.valueOf(config.get("material")))) continue;
                assertTrue(seen.add(String.valueOf(config.get("id"))), config.get("id") + " again in " + file);
            }
        }
        assertEquals(true, seen.contains("BOW"));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(File file) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(file);
        Object items = root == null ? null : root.get("items");
        return items == null ? List.of() : (List<Map<String, Object>>) items;
    }
}
