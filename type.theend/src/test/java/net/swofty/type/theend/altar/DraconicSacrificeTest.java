package net.swofty.type.theend.altar;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DraconicSacrificeTest {
    @Test
    void theEssenceDependsOnSetAndPiece() {
        assertEquals(80, DraconicSacrifice.essence(ItemType.SUPERIOR_DRAGON_CHESTPLATE));
        assertEquals(25, DraconicSacrifice.essence(ItemType.OLD_DRAGON_HELMET));
        assertEquals(60, DraconicSacrifice.essence(ItemType.ASPECT_OF_THE_DRAGON));
        assertEquals(3, DraconicSacrifice.essence(ItemType.ENDER_BELT));
        assertEquals(0, DraconicSacrifice.essence(ItemType.OLD_DRAGON_FRAGMENT));
        assertEquals(0, DraconicSacrifice.essence(ItemType.DIAMOND));
    }

    @Test
    void residueIsARareBonus() {
        Random random = new Random(1);
        int rolls = 200_000;
        int residues = 0;
        for (int i = 0; i < rolls; i++) {
            DraconicSacrifice.Loot loot = DraconicSacrifice.rollBonus(ItemType.WISE_DRAGON_BOOTS, random);
            if (loot != null && loot.item() == ItemType.RITUAL_RESIDUE) residues++;
            assertNull(DraconicSacrifice.rollBonus(ItemType.ENDER_BELT, random));
        }
        assertEquals(0.0123, residues / (double) rolls, 0.001);
    }
}
