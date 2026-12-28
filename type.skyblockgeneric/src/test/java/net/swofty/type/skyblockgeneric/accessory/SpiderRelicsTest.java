package net.swofty.type.skyblockgeneric.accessory;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SpiderRelicsTest {
    @Test
    void pointsToTheNearestRelicThatIsStillMissing() {
        var relic = SpiderRelics.RELICS.getFirst();
        assertEquals(Optional.of(relic), SpiderRelics.nearestMissing(List.of(), relic));
        assertEquals(Optional.of(SpiderRelics.RELICS.get(1)), SpiderRelics.nearestMissing(List.of("0"), relic));
    }

    @Test
    void pointsNowhereOnceAllAreFound() {
        List<String> all = IntStream.range(0, SpiderRelics.RELICS.size()).mapToObj(String::valueOf).toList();
        assertEquals(Optional.empty(), SpiderRelics.nearestMissing(all, SpiderRelics.RELICS.getFirst()));
    }
}
