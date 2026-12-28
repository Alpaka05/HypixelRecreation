package net.swofty.type.skyblockgeneric.item;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.crafting.SkyBlockRecipe;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class EndermanSlayerItemConfigTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @CsvSource({
        "weapons.yml, VOIDWALKER_KATANA, 0",
        "weapons.yml, VOIDEDGE_KATANA, 1",
        "weapons.yml, VORPAL_KATANA, 1",
        "weapons.yml, ATOMSPLIT_KATANA, 1",
        "weapons.yml, GYROKINETIC_WAND, 2",
        "weapons.yml, NULL_EDGE, 0",
        "weapons.yml, NULL_BLADE, 0",
        "miscellaneous/miscellaneous.yml, NULL_OVOID, 0"
    })
    void itemsAreCraftableAndTheirAbilitiesRegistered(String file, String id, int abilities) throws IOException {
        List<Map<String, Object>> configs = configs(file, id);
        assertEquals(1, configs.size());
        ConfigurableSkyBlockItem item = ItemConfigParser.parseItem(configs.getFirst());

        assertNotNull(item);
        CraftableComponent craftable = item.getComponent(CraftableComponent.class);
        assertNotNull(craftable);
        SkyBlockRecipe<?> recipe = craftable.getRecipes().getFirst();
        assertEquals(id, recipe.getResult().getAttributeHandler().getTypeAsString());
        assertEquals(SkyBlockRecipe.RecipeType.VOIDGLOOM_SERAPH, recipe.getRecipeType());
        assertEquals(abilities, item.hasComponent(AbilityComponent.class)
            ? item.getComponent(AbilityComponent.class).getAbilities().size() : 0);
    }

    @Test
    void theWandIsDefinedOnlyOnce() throws IOException {
        assertEquals(List.of(), configs("miscellaneous/dungeon.yml", "GYROKINETIC_WAND"));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> configs(String file, String id) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(
            Path.of("..", "configuration", "skyblock", "items").resolve(file).toFile());
        return ((List<Map<String, Object>>) root.get("items")).stream()
            .filter(entry -> id.equals(entry.get("id")))
            .toList();
    }
}
