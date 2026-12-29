package net.swofty.type.crimsonisle.kuudra;

import net.swofty.type.skyblockgeneric.bestiary.BestiaryRegistry;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KuudraBestiaryTest {
    @Test
    void everyMinionButTheOnesHypixelLeavesOutHasAFamily() {
        BestiaryRegistry.loadAll();

        Set<KuudraMobType> without = EnumSet.noneOf(KuudraMobType.class);
        for (KuudraMobType type : KuudraMobType.values()) {
            if (BestiaryRegistry.family(type.mobId()) == null) without.add(type);
        }

        assertEquals(EnumSet.of(KuudraMobType.OMEGAGMA, KuudraMobType.MAGMA_BACTERIA, KuudraMobType.TENTACLE), without);
    }
}
