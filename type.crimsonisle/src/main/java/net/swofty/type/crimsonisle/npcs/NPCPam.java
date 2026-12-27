package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCPam extends CrimsonVillager {
    public NPCPam() {
        super("<d>Pam", CrimsonLook.PIGLIN, null, new Pos(-631.5, 100, -805.5),
                lines("The layout of our village is so complex...",
                        "I just got a new job, but I don't know how to find the address.",
                        "Navigating around here is really tough..."),
                lines("I haven't managed to find the place yet, but soon!"),
                lines("Hopefully I'll find the way tomorrow."));
    }
}
