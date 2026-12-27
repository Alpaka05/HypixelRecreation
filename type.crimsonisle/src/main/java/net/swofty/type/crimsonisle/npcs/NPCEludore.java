package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCEludore extends CrimsonVillager {
    public NPCEludore() {
        super("<5>Eludore", CrimsonLook.WIZARD, null, new Pos(-101.5, 91, -872.5),
                lines("The Academy was great today, learned a lot of important things.",
                        "I'm just waiting for my friend to arrive so we can walk back home together."),
                lines("My friend should be here any minute now.",
                        "Annyyyyy minute now..."));
    }
}
