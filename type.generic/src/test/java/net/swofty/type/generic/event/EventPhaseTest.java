package net.swofty.type.generic.event;

import net.swofty.type.generic.event.phase.EventPhase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class EventPhaseTest {
    @Test
    void disconnectCleanupReturnsItemsBeforeTheDataIsPersisted() {
        assertTrue(EventPhase.DISCONNECT.priority() < EventPhase.PERSIST.priority());
    }
}
