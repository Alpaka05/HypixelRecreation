package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCPrie extends CrimsonVillager {
    public NPCPrie() {
        super("<d>Prie", CrimsonLook.PIGLIN, null, new Pos(-561.5, 98, -689.5),
                _ -> IslandClock.isDay(),
                lines(),
                lines("There is plenty Sulphur for everyone."));
    }
}
