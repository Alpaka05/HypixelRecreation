package net.swofty.type.skyblockgeneric.farming;

import net.minestom.server.MinecraftServer;
import net.minestom.server.item.Material;
import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RareCropTest {
    @BeforeAll
    static void initialize() {
        MinecraftServer.init();
    }

    @Test
    void theChanceGrowsWithTheWornPieces() {
        assertEquals(0, RareCrop.FERMENTO.chance(Material.CACTUS, Set.of(ItemType.SQUASH_BOOTS)));
        assertEquals(0.005, RareCrop.FERMENTO.chance(Material.CACTUS, Set.of(ItemType.SQUASH_BOOTS, ItemType.SQUASH_HELMET)), 1e-9);
        assertEquals(0.007, RareCrop.FERMENTO.chance(Material.CACTUS, Set.of(ItemType.SQUASH_BOOTS, ItemType.SQUASH_HELMET,
                ItemType.SQUASH_CHESTPLATE, ItemType.SQUASH_LEGGINGS)), 1e-9);
        assertEquals(0, RareCrop.FERMENTO.chance(Material.CACTUS, Set.of(ItemType.SQUASH_BOOTS, ItemType.FERMENTO_HELMET)));
        assertEquals(0, RareCrop.FERMENTO.chance(Material.WHEAT, Set.of(ItemType.SQUASH_BOOTS, ItemType.SQUASH_HELMET)));
    }

    @Test
    void fermentoArmorIncludesTheLowerSets() {
        Set<ItemType> armor = Set.of(ItemType.FERMENTO_BOOTS, ItemType.FERMENTO_LEGGINGS, ItemType.FERMENTO_CHESTPLATE, ItemType.FERMENTO_HELMET);
        assertEquals(0.05, RareCrop.CROPIE.chance(Material.CARROT, armor), 1e-9);
        assertEquals(0.03, RareCrop.SQUASH.chance(Material.COCOA_BEANS, armor), 1e-9);
        assertEquals(0.007, RareCrop.FERMENTO.chance(Material.SUGAR_CANE, armor), 1e-9);
        assertEquals(0.004, RareCrop.HELIANTHUS.chance(Material.SUNFLOWER, armor), 1e-9);
    }

    @Test
    void theHarvestFeastHasNineDifferentCropsInAutumn() {
        for (int year = 1; year < 50; year++) {
            Set<Material> crops = new HashSet<>();
            for (int month = 7; month <= 9; month++) crops.addAll(HarvestFeast.cropsInSeason(year, month));
            assertEquals(9, crops.size());
        }
        assertEquals(List.of(), HarvestFeast.cropsInSeason(5, 6));
        assertEquals(List.of(), HarvestFeast.cropsInSeason(5, 10));
    }
}
