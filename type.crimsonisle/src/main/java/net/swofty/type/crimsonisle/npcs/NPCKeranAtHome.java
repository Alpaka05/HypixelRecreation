package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCKeranAtHome extends CrimsonVillager {
    public NPCKeranAtHome() {
        super("<d>Keran", CrimsonLook.PIGLIN, null, new Pos(-612.5, 108, -669.5),
                _ -> IslandClock.isNight(),
                lines(),
                lines("Make yourself at home!"),
                lines("Sharing is caring!"),
                lines("Protesting sure takes a lot out of you. I need to rest!"),
                lines("Help spread our message! Sulphur for all!"));
    }
}
