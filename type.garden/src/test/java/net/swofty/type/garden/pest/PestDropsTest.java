package net.swofty.type.garden.pest;

import net.swofty.commons.YamlFileUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PestDropsTest {
    private static final int ROLLS = 20_000;
    private static Map<String, Object> config;

    @BeforeAll
    static void readDrops() throws IOException {
        config = YamlFileUtils.loadYaml(new File("../configuration/skyblock/garden/pest_drops.yml"));
    }

    @Test
    void fortuneRaisesTheGuaranteedCrops() {
        assertEquals(3, amountOf(PestDrops.roll(config, "LOCUST", 0, new Random(1)), "ENCHANTED_POTATO"));
        assertEquals(13, amountOf(PestDrops.roll(config, "LOCUST", 105, new Random(1)), "ENCHANTED_POTATO"));
    }

    @Test
    void vinylsDropInTwoOfAHundredAndTwiceAsOftenWithFortune() {
        assertEquals(0.02, frequency("CRICKET", 0, "VINYL_CRICKET_CHOIR"), 0.005);
        assertEquals(0.04, frequency("CRICKET", 600, "VINYL_CRICKET_CHOIR"), 0.006);
    }

    @Test
    void anExclusiveGroupGivesOneDropAtMost() {
        Random random = new Random(1);
        for (int i = 0; i < 1_000; i++) {
            List<PestDrops.Drop> drops = PestDrops.roll(config, "FIELD_MOUSE", 0, random);
            assertEquals(1, drops.stream().filter(drop -> drop.item().startsWith("ENCHANTED_")).count(), drops.toString());
        }
        assertTrue(frequency("FIELD_MOUSE", 0, "ENCHANTED_WHEAT") < 0.2);
        assertEquals(0.1, frequency("FLY", 0, "JELLY"), 0.01);
    }

    private static double frequency(String pest, double fortune, String item) {
        Random random = new Random(1);
        int hits = 0;
        for (int i = 0; i < ROLLS; i++) {
            if (amountOf(PestDrops.roll(config, pest, fortune, random), item) > 0) hits++;
        }
        return hits / (double) ROLLS;
    }

    private static int amountOf(List<PestDrops.Drop> drops, String item) {
        return drops.stream().filter(drop -> drop.item().equals(item)).mapToInt(PestDrops.Drop::amount).sum();
    }
}
