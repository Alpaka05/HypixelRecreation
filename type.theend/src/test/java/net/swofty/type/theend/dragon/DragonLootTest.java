package net.swofty.type.theend.dragon;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DragonLootTest {
    @Test
    void qualityComesFromRankEyesAndDamage() {
        assertEquals(1_200, DragonLoot.quality(8, 1, 1));
        assertEquals(350, DragonLoot.quality(0, 2, 1));
        assertEquals(80, DragonLoot.quality(0, 30, 0.1));
    }

    @Test
    void everyArmorPieceDropsForEnoughQualityAndNeverMoreThanOneMajorDrop() {
        Set<ItemType> pieces = new HashSet<>();
        Random random = new Random(1);
        for (int roll = 0; roll < 2_000; roll++) {
            Map<ItemType, Integer> loot = DragonLoot.roll(EndDragonVariant.SUPERIOR, 500, 1, 0, random);
            Set<ItemType> major = new HashSet<>(loot.keySet());
            major.removeAll(Set.of(ItemType.SUPERIOR_DRAGON_FRAGMENT, ItemType.ENCHANTED_ENDER_PEARL, ItemType.ENDER_PEARL));
            assertTrue(major.size() <= 1, loot.toString());
            pieces.addAll(major);
        }
        assertTrue(pieces.containsAll(Set.of(ItemType.SUPERIOR_DRAGON_HELMET, ItemType.SUPERIOR_DRAGON_CHESTPLATE,
                ItemType.SUPERIOR_DRAGON_LEGGINGS, ItemType.SUPERIOR_DRAGON_BOOTS)), pieces.toString());
        assertFalse(pieces.contains(ItemType.ASPECT_OF_THE_DRAGON));
    }

    @Test
    void lowQualityOnlyGivesFragmentsAndPearls() {
        assertEquals(Map.of(ItemType.OLD_DRAGON_FRAGMENT, 3, ItemType.ENDER_PEARL, 2),
                DragonLoot.roll(EndDragonVariant.OLD, 78, 0, 0, new Random(1)));
    }

    @Test
    void dragonPiperOnlyRaisesTheChanceOfASuperiorDragon() {
        assertEquals(400, countVariants(1, EndDragonVariant.SUPERIOR));
        assertEquals(440, countVariants(1.1, EndDragonVariant.SUPERIOR), 1);
        assertEquals(1_600, countVariants(1, EndDragonVariant.PROTECTOR), 1);
        assertEquals(1_593, countVariants(1.1, EndDragonVariant.STRONG), 1);
    }

    private static long countVariants(double superiorMultiplier, EndDragonVariant variant) {
        return IntStream.range(0, 10_000).filter(roll ->
                EndDragonVariant.choose(superiorMultiplier, roll / 10_000D) == variant).count();
    }
}
