package net.swofty.type.skyblockgeneric.slayer.zombie;

import net.swofty.commons.skyblock.item.attribute.ItemAttribute;
import net.swofty.type.skyblockgeneric.entity.mob.MobType;
import net.minestom.server.entity.EntityType;
import net.minestom.server.MinecraftServer;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.slayer.SlayerMinionMob;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.components.AbilityComponent;
import net.swofty.type.skyblockgeneric.item.components.CraftableComponent;
import net.swofty.type.skyblockgeneric.item.handlers.ability.RegisteredAbility;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ZombieSlayerGearTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
        if (ItemAttribute.getPossibleAttributes().isEmpty()) ItemAttribute.registerItemAttributes();
    }

    @Test
    void swordsOnlyGainDamageAndCombatXpAgainstUndead() {
        var undead = mob(MobType.UNDEAD);
        var infernal = mob(MobType.INFERNAL);

        assertEquals(200F, ZombieSlayerWeapon.UNDEAD_SWORD.modifyDamage(undead, 100F));
        assertEquals(250F, ZombieSlayerWeapon.REVENANT_FALCHION.modifyDamage(undead, 100F));
        assertEquals(300F, ZombieSlayerWeapon.REAPER_FALCHION.modifyDamage(undead, 100F));
        assertEquals(350F, ZombieSlayerWeapon.HALBERD_OF_THE_SHREDDED.modifyDamage(undead, 100F));
        assertEquals(100F, ZombieSlayerWeapon.HALBERD_OF_THE_SHREDDED.modifyDamage(infernal, 100F));

        assertEquals(45D, ZombieSlayerWeapon.REAPER_FALCHION.bonusCombatXp(undead, 100D));
        assertEquals(0D, ZombieSlayerWeapon.REAPER_FALCHION.bonusCombatXp(infernal, 100D));
        assertEquals(0D, ZombieSlayerWeapon.UNDEAD_SWORD.bonusCombatXp(undead, 100D));
        assertNull(ZombieSlayerWeapon.of(ItemType.STICK));
    }

    @Test
    void wandsAreStrongerOnceTheReaperSetWasWornForThreeSeconds() {
        assertEquals(1D, HealingWand.setMultiplier(null, 10_000));
        assertEquals(1D, HealingWand.setMultiplier(8_000L, 10_000));
        assertEquals(1.5D, HealingWand.setMultiplier(7_000L, 10_000));
    }

    @Test
    void consecutiveThrowsDoubleUpToSixteenAndResetAfterAPause() {
        assertEquals(1, HalberdThrow.Combo.nextMultiplier(null, 0));
        int multiplier = 1;
        for (int expected : new int[]{2, 4, 8, 16, 16}) {
            multiplier = HalberdThrow.Combo.nextMultiplier(new HalberdThrow.Combo(multiplier, 0), 1_000);
            assertEquals(expected, multiplier);
        }
        assertEquals(1, HalberdThrow.Combo.nextMultiplier(new HalberdThrow.Combo(16, 0), 60_000));
    }

    @Test
    void configuredGearHasItsAbilityAndCraftsIntoItself() throws IOException {
        Map<String, String> abilities = Map.of(
                "WAND_OF_HEALING", "Small Heal", "WAND_OF_MENDING", "Medium Heal",
                "WAND_OF_RESTORATION", "Big Heal", "WAND_OF_ATONEMENT", "Huge Heal",
                "AXE_OF_THE_SHREDDED", "Throw");
        for (var entry : abilities.entrySet()) {
            var ability = ItemConfigParser.parseItem(config("weapons.yml", entry.getKey()))
                    .getComponent(AbilityComponent.class)
                    .getAbility(RegisteredAbility.AbilityActivation.RIGHT_CLICK);
            assertNotNull(ability, entry.getKey());
            assertEquals(entry.getValue(), ability.getName());
            assertCraftsIntoItself("weapons.yml", entry.getKey());
        }
        assertCraftsIntoItself("combat/craftable.yml", "REVENANT_FALCHION");
        assertCraftsIntoItself("combat/craftable.yml", "REAPER_FALCHION");
        assertCraftsIntoItself("combat/craftable.yml", "REAPER_MASK");
        assertCraftsIntoItself("combat/craftable.yml", "STARRED_REAPER_MASK");
    }

    @SuppressWarnings("unchecked")
    private static void assertCraftsIntoItself(String file, String id) throws IOException {
        assertTrue(ItemConfigParser.parseItem(config(file, id)).hasComponent(CraftableComponent.class), id);
        Map<String, Object> craftable = ((List<Map<String, Object>>) config(file, id).get("components")).stream()
                .filter(component -> "DEFAULT_CRAFTABLE".equals(component.get("id"))).findFirst().orElseThrow();
        for (Map<String, Object> recipe : (List<Map<String, Object>>) craftable.get("recipes")) {
            assertEquals(id, ((Map<String, Object>) recipe.get("result")).get("type"));
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> config(String file, String id) throws IOException {
        Map<String, Object> root = YamlFileUtils.loadYaml(
                Path.of("..", "configuration", "skyblock", "items").resolve(file).toFile());
        return ((List<Map<String, Object>>) root.get("items")).stream()
                .filter(item -> id.equals(item.get("id"))).findFirst().orElseThrow();
    }

    private static SlayerMinionMob mob(MobType type) {
        return SlayerMinionMob.create(UUID.randomUUID(), new SlayerMinionMob.SlayerMinionProfile(
            "Test", 1, EntityType.ZOMBIE, 100, 10, 100, List.of(type)));
    }
}
