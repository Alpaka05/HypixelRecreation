package net.swofty.type.jerrysworkshop.treasure;

import net.swofty.commons.skyblock.item.ItemType;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FrozenTreasuresTest {
    @Test
    void theTalismanIsTenOutOf2761() {
        assertEquals(2_761, FrozenTreasures.totalWeight());
        assertEquals(10, IntStream.range(0, FrozenTreasures.totalWeight())
                .filter(value -> FrozenTreasures.roll(value).item() == ItemType.GLACIAL_TALISMAN).count());
        assertThrows(IllegalArgumentException.class, () -> FrozenTreasures.roll(FrozenTreasures.totalWeight()));
    }
}
