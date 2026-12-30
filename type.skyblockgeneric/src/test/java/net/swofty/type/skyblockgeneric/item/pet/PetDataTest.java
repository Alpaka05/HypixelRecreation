package net.swofty.type.skyblockgeneric.item.pet;

import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.commons.skyblock.item.Rarity;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData;
import net.swofty.commons.skyblock.item.attribute.attributes.ItemAttributePetData.PetData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class PetDataTest {
    @ParameterizedTest
    @EnumSource(value = Rarity.class, names = {"COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC"})
    void everyLevelRoundTripsThroughItsExperience(Rarity rarity) {
        PetData data = new PetData(0, null, null);
        data.setMaxLevel(200);
        for (int level = 1; level <= 200; level++) {
            data.setLevel(level, rarity);
            assertEquals(level, data.getAsLevel(rarity));
            assertEquals(0, data.getExperienceInCurrentLevel(rarity));
        }
    }

    @Test
    void normalPetsStopAtLevelOneHundred() {
        PetData data = new PetData(500_000_000, null, null);
        assertEquals(100, data.getAsLevel(Rarity.LEGENDARY));
        assertTrue(data.isMaxLevel(Rarity.LEGENDARY));
        assertEquals(0, data.getExperienceToNextLevel(Rarity.LEGENDARY));
    }

    @Test
    void dragonsAreHalfwayToMaximumDuringLevelOneHundredFortyThree() {
        PetData data = new PetData(0, null, null);
        data.setMaxLevel(200);
        data.setExperience(data.getExperienceForLevel(200, Rarity.LEGENDARY) / 2D);
        assertEquals(143, data.getAsLevel(Rarity.LEGENDARY));
        assertEquals(0.28, data.getExperienceInCurrentLevel(Rarity.LEGENDARY)
                / data.getExperienceToNextLevel(Rarity.LEGENDARY), 0.01);
    }

    @Test
    void progressIsMeasuredWithinTheLevel() {
        PetData data = new PetData(150, null, null);
        assertEquals(2, data.getAsLevel(Rarity.COMMON));
        assertEquals(50, data.getExperienceInCurrentLevel(Rarity.COMMON));
        assertEquals(110, data.getExperienceToNextLevel(Rarity.COMMON));
    }

    @Test
    void heldItemIsSavedAndOldDataStillLoads() {
        ItemAttributePetData attribute = new ItemAttributePetData();
        attribute.setValue(new PetData(42, null, "Red", ItemType.BIG_TEETH));
        PetData loaded = attribute.loadFromString(attribute.saveIntoString());
        assertEquals(42, loaded.getExperience());
        assertEquals("Red", loaded.getSkinVariant());
        assertEquals(ItemType.BIG_TEETH, loaded.getHeldItem());

        PetData old = attribute.loadFromString("42.0::");
        assertEquals(42, old.getExperience());
        assertNull(old.getHeldItem());
    }

    @Test
    void candyIsSavedAndOldDataStillLoads() {
        ItemAttributePetData attribute = new ItemAttributePetData();
        PetData data = new PetData(42, null, null);
        data.setCandyUsed(3);
        data.setCandyExperience(60_000);
        attribute.setValue(data);
        PetData loaded = attribute.loadFromString(attribute.saveIntoString());
        assertEquals(3, loaded.getCandyUsed());
        assertEquals(60_000, loaded.getCandyExperience());

        PetData old = attribute.loadFromString("42.0:::BIG_TEETH");
        assertEquals(ItemType.BIG_TEETH, old.getHeldItem());
        assertEquals(0, old.getCandyUsed());
    }

    @Test
    void candyIsHiddenOnceALegendaryPetEarnedItsMaximumLevelWithoutIt() {
        PetData data = new PetData(0, null, null);
        assertTrue(data.isCandyHidden(Rarity.COMMON));
        data.setCandyUsed(1);
        data.setCandyExperience(20_000);
        data.setLevel(100, Rarity.LEGENDARY);
        assertFalse(data.isCandyHidden(Rarity.LEGENDARY));
        data.addExperience(20_000, Rarity.LEGENDARY);
        assertTrue(data.isCandyHidden(Rarity.LEGENDARY));
        assertFalse(data.isCandyHidden(Rarity.EPIC));
    }
}
