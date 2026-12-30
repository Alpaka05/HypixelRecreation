package net.swofty.type.skyblockgeneric.item.pet;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointKat;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.KatComponent;
import net.swofty.type.skyblockgeneric.item.components.PetComponent;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatService;
import net.swofty.type.skyblockgeneric.item.handlers.pet.KatUpgrade;
import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KatServiceTest {
    private PetTestPlayer player;

    @BeforeAll
    static void load() throws Exception {
        PetTestPlayer.loadItems();
    }

    @BeforeEach
    void join() {
        player = new PetTestPlayer();
        player.taming = 60;
    }

    @AfterEach
    void leave() {
        player.leave();
    }

    @Test
    void readsPricesAndGivesThreeTenthsOfAPercentPerLevel() {
        KatUpgrade lion = KatService.upgradeOf(PetTestPlayer.pet(ItemType.LION_PET, Rarity.RARE, 1));
        assertEquals(new KatUpgrade(Duration.ofDays(7).toMillis(), 900_000, Map.of()), lion);
        assertEquals(630_000, KatService.coins(PetTestPlayer.pet(ItemType.LION_PET, Rarity.RARE, 100), lion));
        assertEquals(765_000, KatService.coins(PetTestPlayer.pet(ItemType.LION_PET, Rarity.RARE, 50), lion));

        assertEquals(Map.of(ItemType.RABBIT, 512, ItemType.RABBIT_HIDE, 256, ItemType.RABBIT_FOOT, 256),
                KatService.upgradeOf(PetTestPlayer.pet(ItemType.RABBIT_PET, Rarity.COMMON, 1)).items());
        assertNull(KatService.upgradeOf(PetTestPlayer.pet(ItemType.LION_PET, Rarity.LEGENDARY, 1)));
        assertNull(KatService.upgradeOf(PetTestPlayer.pet(ItemType.KUUDRA_PET, Rarity.COMMON, 1)));
    }

    @Test
    void noUpgradeLeadsToARarityWithoutStatistics() {
        for (ItemType type : ItemType.values()) {
            SkyBlockItem pet = new SkyBlockItem(type);
            if (!pet.hasComponent(PetComponent.class)) continue;
            for (Rarity rarity : List.of(Rarity.COMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC, Rarity.LEGENDARY)) {
                pet.getAttributeHandler().setRarity(rarity);
                if (KatService.upgradeOf(pet) == null) continue;
                assertFalse(pet.getComponent(PetComponent.class).getPerLevelStatistics(rarity.upgrade())
                        .getStatisticsBase().values().stream().allMatch(value -> value == 0), type + " " + rarity.upgrade());
            }
        }
    }

    @Test
    void takesPaymentAndReturnsThePetWithItsExperienceAndItem() {
        SkyBlockItem pet = PetTestPlayer.pet(ItemType.ZOMBIE_PET, Rarity.EPIC, 60);
        pet.getAttributeHandler().getPetData().setHeldItem(ItemType.BIG_TEETH);
        double experience = pet.getAttributeHandler().getPetData().getExperience();
        player.setCoins(10_000);
        assertFalse(KatService.hire(player, pet), "without the materials");

        player.addAndUpdateItem(new SkyBlockItem(ItemType.ENCHANTED_ROTTEN_FLESH, 10));
        player.taming = 19;
        assertFalse(KatService.hire(player, pet), "without Taming 20");
        player.taming = 20;
        assertTrue(KatService.hire(player, pet));
        assertEquals(10_000 - 4_100, player.getCoins());
        assertEquals(2, player.getAmountInInventory(ItemType.ENCHANTED_ROTTEN_FLESH));
        assertTrue(KatService.timeLeft(player) > 40_000 && KatService.timeLeft(player) <= 45_000);

        player.addAndUpdateItem(new SkyBlockItem(ItemType.ENCHANTED_ROTTEN_FLESH, 10));
        assertFalse(KatService.hire(player, PetTestPlayer.pet(ItemType.ZOMBIE_PET, Rarity.EPIC, 1)), "one pet at a time");

        SkyBlockItem returned = KatService.collect(player);
        assertEquals(Rarity.LEGENDARY, returned.getAttributeHandler().getRarity());
        assertEquals(experience, returned.getAttributeHandler().getPetData().getExperience());
        assertEquals(ItemType.BIG_TEETH, returned.getAttributeHandler().getPetData().getHeldItem());
        assertEquals(1, player.getAmountInInventory(ItemType.ZOMBIE_PET));
        assertNull(player.getKatData().getPet());
    }

    @Test
    void giftsSkipDaysWithoutLeavingASecondPetBehind() {
        SkyBlockItem pet = PetTestPlayer.pet(ItemType.LION_PET, Rarity.RARE, 1);
        player.getKatData().setKatMap(System.currentTimeMillis() + Duration.ofDays(6).toMillis(), pet);

        KatService.skipTime(player, new SkyBlockItem(ItemType.KAT_BOUQUET).getComponent(KatComponent.class));
        assertEquals(1, player.getKatData().katMap().size());
        assertEquals(1, Duration.ofMillis(KatService.timeLeft(player) + 1000).toDays());
        KatService.skipTime(player, new SkyBlockItem(ItemType.KAT_FLOWER).getComponent(KatComponent.class));
        assertEquals(0, KatService.timeLeft(player));
    }

    @Test
    void profilesWithTheOldFlowerDuplicateKeepTheShorterWait() {
        SkyBlockItem pet = PetTestPlayer.pet(ItemType.LION_PET, Rarity.RARE, 1);
        String saved = pet.toUnderstandable().serialize();
        DatapointKat.PlayerKat loaded = DatapointKat.serializer.deserialize(
                new JSONObject(Map.of("2000", saved, "1000", saved)).toString());
        assertEquals(1000, loaded.getFinishTime());
        assertEquals(1, loaded.katMap().size());
    }
}
