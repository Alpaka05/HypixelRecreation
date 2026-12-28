package net.swofty.type.skyblockgeneric.seasonal;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ZodiacYearTest {
    @ParameterizedTest
    @CsvSource({"8,true,false", "11,false,true", "12,false,false", "20,true,false", "407,false,true",
            "476,true,false", "479,false,true", "480,false,false"})
    void eachYearComesOnceInTwelve(int year, boolean witch, boolean pig) {
        assertEquals(witch, ZodiacYear.WITCH.isActive(year));
        assertEquals(pig, ZodiacYear.PIG.isActive(year));
    }
}
