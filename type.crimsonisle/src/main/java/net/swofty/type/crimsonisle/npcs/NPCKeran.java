package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCKeran extends CrimsonVillager {
    public NPCKeran() {
        super("<d>Keran", CrimsonLook.PIGLIN, null, new Pos(-561.5, 98, -687.5),
                _ -> IslandClock.isDay(),
                lines(),
                lines("Sulphurcare is our proposal - no taxes on Sulphur!",
                        "Any Piglin should have access to their share of the stash."));
    }
}
