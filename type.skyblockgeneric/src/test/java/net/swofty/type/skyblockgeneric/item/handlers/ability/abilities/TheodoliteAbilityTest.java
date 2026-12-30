package net.swofty.type.skyblockgeneric.item.handlers.ability.abilities;

import net.minestom.server.coordinate.Pos;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TheodoliteAbilityTest {
    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "40|40|<a>The target is around <e>40 <a>blocks above, at a <e>45 <a>degrees angle!",
            "-14|26|<a>The target is around <e>15 <a>blocks below, at a <e>30 <a>degrees angle!",
            "2|50|<a>You are at the exact height!"})
    void readsTheHeightAndTheAngleInStepsOfFive(double height, double distance, String expected) {
        assertEquals(expected, TheodoliteAbility.reading(new Pos(0, 80, 0), new Pos(0, 80 + height, distance)));
    }
}
