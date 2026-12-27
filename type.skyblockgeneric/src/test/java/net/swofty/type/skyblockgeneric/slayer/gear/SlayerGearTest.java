package net.swofty.type.skyblockgeneric.slayer.gear;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.hub.MobRuinsWolf;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs.MobMinionCow;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs.MobMinionSpider;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.handlers.ability.AbilityRegistry;
import net.swofty.type.skyblockgeneric.item.set.ArmorSetRegistry;
import net.swofty.type.skyblockgeneric.item.set.effects.MastiffAbsoluteUnitEffect;
import net.swofty.type.skyblockgeneric.item.set.effects.RadioactiveEffect;
import net.swofty.type.skyblockgeneric.item.set.effects.SpiderBulwarkEffect;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class SlayerGearTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void swordsOnlyWorkAgainstTheirPrey() {
        SkyBlockMob spider = new MobMinionSpider();
        SkyBlockMob wolf = new MobRuinsWolf();
        SkyBlockMob cow = new MobMinionCow();

        assertEquals(3.5, SlayerSword.SCORPION_FOIL.outgoingMultiplier(spider, null));
        assertEquals(1, SlayerSword.SCORPION_FOIL.outgoingMultiplier(wolf, null));
        assertEquals(30, SlayerSword.SCORPION_FOIL.combatWisdomAgainst(spider));

        assertEquals(2.5, SlayerSword.POOCH_SWORD.outgoingMultiplier(wolf, null));
        assertEquals(4, SlayerSword.POOCH_SWORD.outgoingMultiplier(wolf, ArmorSetRegistry.MASTIFF));
        assertEquals(1, SlayerSword.POOCH_SWORD.outgoingMultiplier(cow, ArmorSetRegistry.MASTIFF));
        assertEquals(0.8, SlayerSword.SHAMAN_SWORD.incomingMultiplier(cow));
        assertEquals(1, SlayerSword.SCORPION_FOIL.incomingMultiplier(cow));
        assertNull(SlayerSword.of(ItemType.HYPERION));
        assertEquals(1_200_000, SlayerAbilities.smashDamage(300_000, 0.25, 12));
    }

    @Test
    void mastiffTurnsDefenseIntoCritDamageAndCritDamageIntoHealth() {
        ItemStatistics worn = new MastiffAbsoluteUnitEffect().convertStatistics(ItemStatistics.builder()
            .withBase(ItemStatistic.DEFENSE, 500D)
            .withBase(ItemStatistic.CRITICAL_DAMAGE, 250D)
            .withBase(ItemStatistic.HEALTH, 1_000D).build());

        assertEquals(300, worn.getOverall(ItemStatistic.DEFENSE), 1e-6);
        assertEquals(400, worn.getOverall(ItemStatistic.CRITICAL_DAMAGE), 1e-6);
        assertEquals(1_200, worn.getOverall(ItemStatistic.HEALTH), 1e-6);
    }

    @Test
    void radioactiveStopsAtAThousandStrength() {
        ItemStatistics strong = ItemStatistics.builder().withBase(ItemStatistic.STRENGTH, 2_500D).build();
        assertEquals(100, new RadioactiveEffect().convertStatistics(strong).getOverall(ItemStatistic.CRITICAL_DAMAGE));
    }

    @Test
    void bulwarkGrowsWithSpiderKillsStoredOnThePiece() {
        assertEquals(0, SpiderBulwarkEffect.defenseFor(49));
        assertEquals(20, SpiderBulwarkEffect.defenseFor(50));
        assertEquals(110, SpiderBulwarkEffect.defenseFor(2_999));
        assertEquals(285, SpiderBulwarkEffect.defenseFor(1_000_000));

        SkyBlockItem helmet = new SkyBlockItem(ItemType.TARANTULA_HELMET);
        helmet.getAttributeHandler().setSpiderKills(1_234);
        assertEquals(1_234, new SkyBlockItem(helmet.getItemStack()).getAttributeHandler().getSpiderKills());
    }

    @Test
    void venomWeakensHealing() {
        SkyBlockMob spider = new MobMinionSpider();
        assertEquals(1, Venom.healingMultiplier(spider));
        Venom.apply(spider, 0.4);
        assertEquals(0.6, Venom.healingMultiplier(spider), 1e-9);
    }

    @Test
    void configuredRecipesAndAbilitiesExist() throws Exception {
        for (String id : List.of("RECLUSE_FANG", "TARANTULA_FANG", "SCORPION_FOIL", "EDIBLE_MACE", "SHAMAN_SWORD", "POOCH_SWORD")) {
            Map<String, Object> craftable = component("weapons.yml", id, "DEFAULT_CRAFTABLE");
            assertIngredientsExist(craftable);
            List<String> abilities = cast(component("weapons.yml", id, "ABILITY").get("abilities"));
            abilities.forEach(ability -> assertNotNull(AbilityRegistry.getAbility(ability), ability));
        }
        for (String id : List.of("MASTIFF_HELMET", "MASTIFF_CHESTPLATE", "MASTIFF_LEGGINGS", "MASTIFF_BOOTS")) {
            assertIngredientsExist(component("armor/mastiff.yml", id, "DEFAULT_CRAFTABLE"));
        }
    }

    private static void assertIngredientsExist(Map<String, Object> craftable) {
        List<Map<String, Object>> recipes = cast(craftable.get("recipes"));
        for (Map<String, Object> recipe : recipes) {
            Map<String, Map<String, Object>> ingredients = cast(recipe.get("ingredients"));
            ingredients.values().stream().map(ingredient -> String.valueOf(ingredient.get("type")))
                .filter(type -> !type.equals("AIR"))
                .forEach(type -> assertDoesNotThrow(() -> ItemType.valueOf(type), type));
        }
    }

    private static Map<String, Object> component(String file, String item, String component) throws Exception {
        Path path = Path.of("configuration/skyblock/items", file);
        if (!Files.exists(path)) path = Path.of("..").resolve(path);
        List<Map<String, Object>> items = cast(YamlFileUtils.loadYaml(path.toFile()).get("items"));
        Map<String, Object> found = items.stream().filter(entry -> item.equals(entry.get("id"))).findFirst().orElseThrow();
        List<Map<String, Object>> components = cast(found.get("components"));
        return components.stream().filter(entry -> component.equals(entry.get("id"))).findFirst().orElseThrow();
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }
}
