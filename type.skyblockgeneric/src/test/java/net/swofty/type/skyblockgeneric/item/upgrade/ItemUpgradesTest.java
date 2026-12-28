package net.swofty.type.skyblockgeneric.item.upgrade;

import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.PotatoType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.type.skyblockgeneric.enchantment.EnchantmentType;
import net.swofty.type.skyblockgeneric.enchantment.SkyBlockEnchantment;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.EssenceRequirement;
import net.swofty.type.skyblockgeneric.item.components.UpgradesComponent.UpgradeRequirement.ItemRequirement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ItemUpgradesTest {
    private static final Path ITEMS = Path.of("..", "configuration", "skyblock", "items");

    @BeforeAll
    static void loadItems() throws IOException {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
        for (String file : List.of("crimson.yml", "combat/crimson_isle_drops.yml", "armor/crimson.yml", "armor/aurora.yml", "armor/terror.yml",
                "armor/hollow.yml", "armor/fervor.yml", "equipment/crimson_isle.yml")) {
            for (Map<String, Object> item : items(file)) {
                assertNotNull(ItemConfigParser.parseItem(item), String.valueOf(item.get("id")));
            }
        }
        for (Map<String, Object> item : items("weapons.yml")) {
            if (List.of("BLADE_OF_THE_VOLCANO", "FIRE_VEIL_WAND").contains(item.get("id"))) ItemConfigParser.parseItem(item);
        }
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> items(String file) throws IOException {
        return (List<Map<String, Object>>) YamlFileUtils.loadYaml(ITEMS.resolve(file).toFile()).get("items");
    }

    @Test
    void everyConfiguredComponentParses() throws IOException {
        for (String file : List.of("crimson.yml", "armor/crimson.yml", "armor/hollow.yml", "equipment/crimson_isle.yml")) {
            for (Map<String, Object> config : items(file)) {
                SkyBlockItem item = new SkyBlockItem(ItemType.valueOf((String) config.get("id")));
                for (Map<String, Object> component : castList(config.get("components"))) {
                    if (component.get("id").equals("UPGRADES")) {
                        assertTrue(item.hasComponent(UpgradesComponent.class), String.valueOf(config.get("id")));
                    }
                }
            }
        }
        assertNotNull(new SkyBlockItem(ItemType.FIRE_VEIL_WAND).getComponent(AbilityComponent.class).getAbilities().getFirst());
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> castList(Object value) {
        return (List<Map<String, Object>>) value;
    }

    @Test
    void everyStarAddsTwoPercentOfTheBaseStatistics() {
        SkyBlockItem item = new SkyBlockItem(ItemType.CRIMSON_CHESTPLATE);
        assertEquals(230, item.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH), 1e-6);
        item.getAttributeHandler().setUpgradeLevel(10);
        assertEquals(276, item.getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH), 1e-6);
        assertEquals(10, new SkyBlockItem(item.getItemStack()).getAttributeHandler().getUpgradeLevel());
    }

    @Test
    void tenStarsAreRequiredBeforePrestigingAndAreLostByIt() {
        SkyBlockItem item = new SkyBlockItem(ItemType.CRIMSON_HELMET);
        ItemUpgrades.NextUpgrade first = ItemUpgrades.next(item);
        assertFalse(first.prestige());
        assertEquals(new EssenceRequirement("CRIMSON", 30), first.requirements().getFirst().requirementData());

        item.getAttributeHandler().setUpgradeLevel(10);
        item.getAttributeHandler().setRecombobulated(true);
        ItemUpgrades.NextUpgrade prestige = ItemUpgrades.next(item);
        assertTrue(prestige.prestige());
        assertEquals(ItemType.HOT_CRIMSON_HELMET, prestige.result().getItemType());
        assertEquals(0, prestige.result().getAttributeHandler().getUpgradeLevel());
        assertTrue(prestige.result().getAttributeHandler().isRecombobulated());
        assertEquals(202, prestige.result().getAttributeHandler().getStatistics().getOverall(ItemStatistic.HEALTH), 1e-6);
        assertTrue(prestige.requirements().stream().anyMatch(cost ->
                cost.requirementData().equals(new ItemRequirement(ItemType.KUUDRA_TEETH, 10))));
        assertTrue(prestige.requirements().stream().anyMatch(cost -> cost.requirementData().equals(2_000_000)));
    }

    @Test
    void prestigingKeepsEnchantmentsAndHotPotatoBooks() {
        SkyBlockItem item = new SkyBlockItem(ItemType.TERROR_BOOTS);
        item.getAttributeHandler().setUpgradeLevel(10);
        item.getAttributeHandler().addEnchantment(new SkyBlockEnchantment(EnchantmentType.GROWTH, 5));
        item.getAttributeHandler().getHotPotatoBookData().setPotatoType(PotatoType.ARMOR);
        item.getAttributeHandler().getHotPotatoBookData().addAmount(ItemType.HOT_POTATO_BOOK, 10);

        SkyBlockItem prestiged = new SkyBlockItem(ItemUpgrades.next(item).result().getItemStack());

        assertEquals(ItemType.HOT_TERROR_BOOTS, prestiged.getItemType());
        assertEquals(5, prestiged.getAttributeHandler().getEnchantment(EnchantmentType.GROWTH).level());
        assertEquals(10, prestiged.getAttributeHandler().getHotPotatoBookData().getTotalAmount());
    }

    @Test
    void infernalArmorEndsAtFifteenStars() {
        SkyBlockItem item = new SkyBlockItem(ItemType.INFERNAL_AURORA_BOOTS);
        item.getAttributeHandler().setUpgradeLevel(14);
        assertNotNull(ItemUpgrades.next(item));
        item.getAttributeHandler().setUpgradeLevel(15);
        assertNull(ItemUpgrades.next(item));
    }

    @Test
    void salvagingRefundsHalfOfTheSpentUpgrades() {
        SkyBlockItem blade = new SkyBlockItem(ItemType.BLADE_OF_THE_VOLCANO);
        assertEquals(new EssenceRequirement("CRIMSON", 10), ItemUpgrades.salvageRewards(blade).getFirst().requirementData());
        blade.getAttributeHandler().setUpgradeLevel(2);
        var rewards = ItemUpgrades.salvageRewards(blade).stream().map(reward -> reward.requirementData()).toList();
        assertTrue(rewards.contains(new EssenceRequirement("CRIMSON", 40)), rewards.toString());
        assertTrue(rewards.contains(new ItemRequirement(ItemType.LUMP_OF_MAGMA, 7)), rewards.toString());
        assertTrue(ItemUpgrades.salvageRewards(new SkyBlockItem(ItemType.MAGMA_CHUNK)).isEmpty());
    }

    @Test
    void starsAreRecolouredEveryFiveLevels() {
        assertEquals("✪✪✪", ItemUpgrades.stars(3).plain());
        for (int level = 5; level <= 15; level++) assertEquals("✪✪✪✪✪", ItemUpgrades.stars(level).plain());
    }
}
