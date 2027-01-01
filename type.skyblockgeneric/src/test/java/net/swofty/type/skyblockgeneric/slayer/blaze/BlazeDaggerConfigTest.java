package net.swofty.type.skyblockgeneric.slayer.blaze;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.swofty.type.skyblockgeneric.item.ConfigurableSkyBlockItem;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.components.ItemRequirementsComponent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlazeDaggerConfigTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");

    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @ParameterizedTest
    @CsvSource({
        "FIREDUST_DAGGER,2,ASHEN,1.2,1.1,1,15",
        "BURSTFIRE_DAGGER,4,ASHEN,1.5,1.2,1,30",
        "HEARTFIRE_DAGGER,6,ASHEN,2,1.5,1,45",
        "STARRED_HEARTFIRE_DAGGER,6,ASHEN,2,1.5,1,45",
        "MAWDUST_DAGGER,2,SPIRIT,1.5,1,1.2,15",
        "BURSTMAW_DAGGER,4,SPIRIT,2.5,1,1.5,30",
        "HEARTMAW_DAGGER,6,SPIRIT,3.5,1,2,45",
        "STARRED_HEARTMAW_DAGGER,6,SPIRIT,3.5,1,2,45"
    })
    void daggersAreCraftableAndCarryTheirBonuses(String id, int slayerLevel, Attunement first, double infernal,
                                                 double wither, double skeletal, double wisdom) throws IOException {
        ConfigurableSkyBlockItem config = parse(ITEMS.resolve("weapons.yml"), id);
        ItemRequirementsComponent.Requirement requirement =
            component(config, ItemRequirementsComponent.class).getRequirements().getFirst();
        assertEquals(ItemRequirementsComponent.Type.SLAYER, requirement.type());
        assertEquals(slayerLevel, requirement.level());
        assertEquals("Blaze Slayer " + slayerLevel, requirement.display());

        CraftableComponent craftable = component(config, CraftableComponent.class);
        assertEquals(ItemType.valueOf(id),
            craftable.getRecipes().getFirst().getResult().getAttributeHandler().getPotentialType());

        SkyBlockItem dagger = new SkyBlockItem(ItemType.valueOf(id));
        assertEquals(first, BlazeDaggers.attunementOf(dagger));
        assertEquals(infernal, BlazeDaggers.damageMultiplier(dagger, List.of(MobType.INFERNAL)));
        assertEquals(wither, BlazeDaggers.damageMultiplier(dagger, List.of(MobType.WITHER)));
        assertEquals(skeletal, BlazeDaggers.damageMultiplier(dagger, List.of(MobType.SKELETAL)));
        assertEquals(wisdom, BlazeDaggers.combatWisdom(dagger, List.of(MobType.INFERNAL)));
        assertEquals(0, BlazeDaggers.combatWisdom(dagger, List.of(MobType.UNDEAD)));
        assertTrue(BlazeDaggers.lore(dagger).stream()
            .anyMatch(line -> line.plain().equals("Attuned: " + first.cleanName())));
    }

    @Test
    void otherItemsAreNoDaggers() {
        SkyBlockItem stick = new SkyBlockItem(ItemType.STICK);
        assertNull(BlazeDaggers.attunementOf(stick));
        assertEquals(1, BlazeDaggers.damageMultiplier(stick, List.of(MobType.INFERNAL)));
        assertTrue(BlazeDaggers.lore(stick).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"AMALGAMATED_CRIMSONITE_NEW,2", "MOLTEN_POWDER,1", "INFERNO_VERTEX,1"})
    void materialsAreCraftable(String id, int amount) throws IOException {
        ConfigurableSkyBlockItem config = parse(ITEMS.resolve("combat").resolve("blaze_slayer.yml"), id);
        assertEquals(amount, component(config, CraftableComponent.class).getRecipes().getFirst().getResult().getAmount());
    }

    @SuppressWarnings("unchecked")
    private static ConfigurableSkyBlockItem parse(Path file, String id) throws IOException {
        List<Map<String, Object>> items = (List<Map<String, Object>>) YamlFileUtils.loadYaml(file.toFile()).get("items");
        return ItemConfigParser.parseItem(items.stream().filter(item -> id.equals(item.get("id"))).findFirst().orElseThrow());
    }

    private static <T extends net.swofty.type.skyblockgeneric.item.SkyBlockItemComponent> T component(
        ConfigurableSkyBlockItem item, Class<T> type) {
        T component = item.getComponent(type);
        assertNotNull(component);
        return component;
    }
}
