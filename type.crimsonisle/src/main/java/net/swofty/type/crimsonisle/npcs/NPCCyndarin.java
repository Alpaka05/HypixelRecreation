package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCCyndarin extends CrimsonVillager {
    public NPCCyndarin() {
        super("<5>Cyndarin", CrimsonLook.WIZARD, null, new Pos(-204.5, 112, -956.5),
                lines(),
                lines("I like to use this path to go to the <5>Cathedral<f>.",
                        "It's much more quiet around here, I can clear my head."));
    }
}
