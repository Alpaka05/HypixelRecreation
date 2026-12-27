package net.swofty.type.skyblockgeneric.fishing.tag;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EventTagTest {
    @ParameterizedTest
    @CsvSource({"8,25,false", "8,26,true", "8,31,true", "9,1,true", "9,3,true", "9,4,false", "7,30,false"})
    void spookyCreaturesBiteWhileTheFearMongererIsAround(int month, int day, boolean expected) {
        assertEquals(expected, EventTag.isFearMongererAround(month, day));
    }
}
