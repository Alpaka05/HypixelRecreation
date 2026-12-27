package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCEdelis extends CrimsonVillager {
    public NPCEdelis() {
        super("<d>Edelis", CrimsonLook.ENCHANTRESS, null, new Pos(-61.5, 107, -812.5),
                _ -> IslandClock.isDay(),
                lines("This is the <9>Statue of the Hero<f>. I come here every day to pray.",
                        "The legend says that a Hero arrived centuries ago, and helped us in times of need.",
                        "Some of us still believe that the Hero will come back one day."),
                lines("What do you think? Do you believe in the Hero too?"),
                lines("Do you think the Hero was a man or a woman? There is so little information that remains..."));
    }
}
