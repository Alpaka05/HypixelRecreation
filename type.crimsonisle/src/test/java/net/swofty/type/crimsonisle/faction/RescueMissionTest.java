package net.swofty.type.crimsonisle.faction;

import net.minestom.server.coordinate.Pos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RescueMissionTest {
    private static final Pos GUARD = new Pos(0, 100, 0);

    @Test
    void sneakingGetsPastGuardsThatHearSprintingPlayers() {
        Pos player = new Pos(6, 100, 0);

        assertTrue(RescueMission.isNoticed(GUARD, player, RescueMission.hearingRange(false, true)));
        assertFalse(RescueMission.isNoticed(GUARD, player, RescueMission.hearingRange(false, false)));
        assertFalse(RescueMission.isNoticed(GUARD, player.withX(3), RescueMission.hearingRange(true, false)));
    }

    @Test
    void guardsDoNotNoticePlayersOnOtherFloors() {
        assertFalse(RescueMission.isNoticed(GUARD, new Pos(0, 104, 0), RescueMission.hearingRange(false, true)));
    }
}
