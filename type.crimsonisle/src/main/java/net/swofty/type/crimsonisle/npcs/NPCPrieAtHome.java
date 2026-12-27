package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCPrieAtHome extends CrimsonVillager {
    public NPCPrieAtHome() {
        super("<d>Prie", CrimsonLook.PIGLIN, null, new Pos(-611.5, 108, -661.5),
                _ -> IslandClock.isNight(),
                lines(),
                lines("It takes all of us to enact change!"),
                lines("Feel free to look around!"),
                lines("It's not much, but Keran and I love it here!"),
                lines("Back to the old grind tomorrow! For now...time to rest!"));
    }
}
