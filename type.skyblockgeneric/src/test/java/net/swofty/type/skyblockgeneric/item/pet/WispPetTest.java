package net.swofty.type.skyblockgeneric.item.pet;

import net.swofty.type.skyblockgeneric.item.handlers.pet.PetAbilityRegistry;
import java.io.File;
import java.util.List;
import java.util.Map;
import net.swofty.commons.YamlFileUtils;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import net.swofty.commons.skyblock.statistics.ItemStatistic;
import net.swofty.commons.skyblock.statistics.ItemStatistics;
import net.swofty.type.skyblockgeneric.entity.mob.SkyBlockMob;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.crimsonisle.MobCrimsonBlaze;
import net.swofty.type.skyblockgeneric.entity.mob.mobs.minionMobs.MobMinionCow;
import net.swofty.type.skyblockgeneric.item.ItemConfigParser;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.components.PetFoodComponent;
import net.swofty.type.skyblockgeneric.item.components.WispUpgradeComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.WispPets;
import net.swofty.type.skyblockgeneric.item.handlers.pet.abstr.PetEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WispPetTest {
    private PetTestPlayer player;

    @BeforeAll
    @SuppressWarnings("unchecked")
    static void load() throws Exception {
        PetTestPlayer.loadItems();
        Map<String, Object> gabagool = YamlFileUtils.loadYaml(new File("../configuration/skyblock/items/combat/inferno_minion.yml"));
        ((List<Map<String, Object>>) gabagool.get("items")).forEach(ItemConfigParser::parseItem);
    }

    @BeforeEach
    void join() {
        player = new PetTestPlayer();
    }

    @AfterEach
    void leave() {
        player.leave();
        List.copyOf(SkyBlockMob.getMobs()).forEach(SkyBlockMob::remove);
    }

    @Test
    void theSubzeroWispHasItsRealStatistics() {
        SkyBlockItem wisp = summon(ItemType.SUBZERO_WISP_PET, 100);
        ItemStatistics statistics = wisp.getComponent(PetComponent.class).getStatistics(wisp);
        assertEquals(600, statistics.getOverall(ItemStatistic.HEALTH), 1e-6);
        assertEquals(35, statistics.getOverall(ItemStatistic.TRUE_DEFENSE), 1e-6);
        assertEquals(25, statistics.getOverall(ItemStatistic.DAMAGE), 1e-6);
        assertEquals(250, statistics.getOverall(ItemStatistic.INTELLIGENCE), 1e-6);
        assertEquals(List.of("Icehammer", "Bulwark", "Blaze Slayer", "Extinguish", "Ephemeral Stability"), abilities(wisp));
        assertEquals(List.of("Drophammer", "Bulwark", "Blaze Slayer"), abilities(new SkyBlockItem(ItemType.DROPLET_WISP_PET)));
        assertEquals(14, player.getPetData().dispatch(new PetEvent.ManaRegen(player, null, 10)).amount(), 1e-6);
    }

    @Test
    void killedBlazesTurnIntoDefenseAgainstThem() {
        SkyBlockItem wisp = summon(ItemType.FROST_WISP_PET, 100);
        SkyBlockMob blaze = new MobCrimsonBlaze();
        SkyBlockMob cow = new MobMinionCow();
        PetData data = wisp.getAttributeHandler().getPetData();
        data.setBlazeKills(99);
        assertEquals(0, WispPets.defenseAgainst(player, blaze));
        player.getPetData().dispatch(new PetEvent.KilledMob(player, null, cow));
        assertEquals(99, data.getBlazeKills());
        player.getPetData().dispatch(new PetEvent.KilledMob(player, null, blaze));
        assertEquals(100, data.getBlazeKills());
        assertEquals(30, WispPets.defenseAgainst(player, blaze));
        assertEquals(3, WispPets.trueDefenseAgainst(player, blaze));
        assertEquals(0, WispPets.defenseAgainst(player, cow));
        assertEquals(40, WispPets.combatWisdom(player, blaze), 1e-6);
        assertEquals(0, WispPets.combatWisdom(player, cow));
        assertTrue(wisp.getLoreText(player).stream().anyMatch(line -> line.plain().contains("(100/200)")));

        data.setBlazeKills(1_000_000);
        assertEquals(600, WispPets.defenseAgainst(player, blaze));
        assertEquals(60, WispPets.trueDefenseAgainst(player, blaze));
        assertNull(WispPets.nextBulwark(data));
    }

    @Test
    void onlyASummonedWispHelpsInTheFight() {
        player.own(ItemType.SUBZERO_WISP_PET, Rarity.LEGENDARY, 100).getAttributeHandler().getPetData().setBlazeKills(500);
        assertEquals(1, WispPets.firePillarHits(player));
        assertEquals(0, WispPets.defenseAgainst(player, new MobCrimsonBlaze()));
        player.getPetData().setEnabled(ItemType.SUBZERO_WISP_PET, true);
        assertEquals(2, WispPets.firePillarHits(player));
        assertEquals(135, WispPets.defenseAgainst(player, new MobCrimsonBlaze()));
    }

    @Test
    void wispsEatGabagoolAndNothingElse() {
        SkyBlockItem wisp = summon(ItemType.DROPLET_WISP_PET, 1);
        SkyBlockItem lion = player.own(ItemType.LION_PET, Rarity.LEGENDARY, 1);
        SkyBlockItem gabagool = new SkyBlockItem(ItemType.HEAVY_GABAGOOL, 2);
        SkyBlockItem candy = new SkyBlockItem(ItemType.SIMPLE_CARROT_CANDY);
        player.addAndUpdateItem(gabagool);
        player.addAndUpdateItem(candy);
        assertFalse(gabagool.getComponent(PetFoodComponent.class).feed(player, gabagool, lion));
        assertFalse(candy.getComponent(PetFoodComponent.class).feed(player, candy, wisp));
        assertTrue(gabagool.getComponent(PetFoodComponent.class).feed(player, gabagool, wisp));
        assertEquals(102_400, wisp.getAttributeHandler().getPetData().getExperience());
        assertEquals(1, player.getAmountInInventory(ItemType.HEAVY_GABAGOOL));
    }

    @Test
    void anUpgradeStoneKeepsTheKillsAndTheItem() {
        SkyBlockItem droplet = summon(ItemType.DROPLET_WISP_PET, 79);
        droplet.getAttributeHandler().getPetData().setBlazeKills(250);
        droplet.getAttributeHandler().getPetData().setHeldItem(ItemType.BUBBLEGUM);
        WispUpgradeComponent frost = hold(ItemType.UPGRADE_STONE_FROST);
        assertFalse(frost.upgrade(player, droplet), "below level 80");
        droplet.getAttributeHandler().getPetData().setLevel(80, Rarity.UNCOMMON);
        assertFalse(hold(ItemType.UPGRADE_STONE_GLACIAL).upgrade(player, droplet), "not a Frost Wisp");

        assertTrue(hold(ItemType.UPGRADE_STONE_FROST).upgrade(player, droplet));
        assertTrue(player.getItemInMainHand().isAir());
        assertNull(player.getPetData().getPet(ItemType.DROPLET_WISP_PET));
        SkyBlockItem upgraded = player.getPetData().getEnabledPet();
        assertNotNull(upgraded);
        assertEquals(ItemType.FROST_WISP_PET, upgraded.getAttributeHandler().getPotentialType());
        assertEquals(Rarity.RARE, upgraded.getAttributeHandler().getRarity());
        PetData data = upgraded.getAttributeHandler().getPetData();
        assertEquals(1, data.getAsLevel(Rarity.RARE));
        assertEquals(250, data.getBlazeKills());
        assertEquals(ItemType.BUBBLEGUM, data.getHeldItem());
    }

    @Test
    void killsAreSavedAndOldPetsStillLoad() {
        ItemAttributePetData attribute = new ItemAttributePetData();
        PetData data = new PetData(1234, null, null, ItemType.BUBBLEGUM);
        data.setBlazeKills(777);
        attribute.setValue(data);
        PetData loaded = attribute.loadFromString(attribute.saveIntoString());
        assertEquals(777, loaded.getBlazeKills());
        assertEquals(ItemType.BUBBLEGUM, loaded.getHeldItem());

        PetData old = attribute.loadFromString("500.0:::BUBBLEGUM:3:60000.0");
        assertEquals(500, old.getExperience());
        assertEquals(3, old.getCandyUsed());
        assertEquals(0, old.getBlazeKills());
    }

    private WispUpgradeComponent hold(ItemType stone) {
        SkyBlockItem item = new SkyBlockItem(stone);
        player.setItemInMainHand(item.getItemStack());
        return item.getComponent(WispUpgradeComponent.class);
    }

    private List<String> abilities(SkyBlockItem pet) {
        return PetAbilityRegistry.getAbilities(pet).stream()
                .map(ability -> ability.getName(pet.getAttributeHandler().getRarity())).toList();
    }

    private SkyBlockItem summon(ItemType type, int level) {
        SkyBlockItem pet = player.own(type, new SkyBlockItem(type).getAttributeHandler().getRarity(), level);
        player.getPetData().setEnabled(type, true);
        return pet;
    }
}
