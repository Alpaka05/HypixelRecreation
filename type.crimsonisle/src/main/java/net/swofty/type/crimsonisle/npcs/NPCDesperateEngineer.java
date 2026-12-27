package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCDesperateEngineer extends CrimsonVillager {
    public NPCDesperateEngineer() {
        super("Desperate Engineer", CrimsonLook.WIZARD, null, new Pos(-289.5, 127, -982.7),
                lines(),
                lines("I hate Blazes. Blazes are terrible. Blazes hurt. Blazes make me cry."));
    }
}
