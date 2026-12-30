package net.swofty.type.skyblockgeneric.item.pet;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import net.swofty.type.skyblockgeneric.item.SkyBlockItem;
import net.swofty.type.skyblockgeneric.item.components.PetFoodComponent;
import net.swofty.type.skyblockgeneric.item.components.PetItemComponent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PetFoodTest {
    private PetTestPlayer player;

    @BeforeAll
    static void load() throws Exception {
        PetTestPlayer.loadItems();
    }

    @BeforeEach
    void join() {
        player = new PetTestPlayer();
    }

    @AfterEach
    void leave() {
        player.leave();
    }

    @Test
    void aPetEatsTenCandyInItsLife() {
        SkyBlockItem pet = player.own(ItemType.LION_PET, Rarity.LEGENDARY, 1);
        SkyBlockItem candy = new SkyBlockItem(ItemType.SIMPLE_CARROT_CANDY, 12);
        player.addAndUpdateItem(candy);
        PetFoodComponent food = candy.getComponent(PetFoodComponent.class);
        for (int i = 0; i < 10; i++) assertTrue(food.feed(player, candy, pet));
        assertFalse(food.feed(player, candy, pet));

        PetData data = pet.getAttributeHandler().getPetData();
        assertEquals(200_000, data.getExperience());
        assertEquals(10, data.getCandyUsed());
        assertEquals(2, player.getAmountInInventory(ItemType.SIMPLE_CARROT_CANDY));
        assertTrue(player.plainMessages().contains("Your Lion leveled up to level " + data.getAsLevel(Rarity.LEGENDARY) + "!"));
        assertTrue(pet.getLoreText(player).stream().anyMatch(line -> line.plain().equals("(10/10) Pet Candy Used")));
    }

    @Test
    void feedingNeedsTheFoodAndAPetThatCanGrow() {
        SkyBlockItem candy = new SkyBlockItem(ItemType.ULTIMATE_CARROT_CANDY);
        PetFoodComponent food = candy.getComponent(PetFoodComponent.class);
        assertEquals(1_500_000, food.getExperience());
        assertFalse(food.feed(player, candy, PetTestPlayer.pet(ItemType.LION_PET, Rarity.EPIC, 1)));
        player.addAndUpdateItem(candy);
        assertFalse(food.feed(player, candy, PetTestPlayer.pet(ItemType.LION_PET, Rarity.EPIC, 100)));
        assertEquals(1, player.getAmountInInventory(ItemType.ULTIMATE_CARROT_CANDY));
    }

    @Test
    void bubblegumDoublesTheDurationOfDeployables() {
        assertEquals(1, PetItemComponent.deployableDuration(player));
        SkyBlockItem pet = player.own(ItemType.LION_PET, Rarity.LEGENDARY, 1);
        pet.getAttributeHandler().getPetData().setHeldItem(ItemType.BUBBLEGUM);
        assertEquals(1, PetItemComponent.deployableDuration(player));
        player.getPetData().setEnabled(ItemType.LION_PET, true);
        assertEquals(2, PetItemComponent.deployableDuration(player));
    }
}
