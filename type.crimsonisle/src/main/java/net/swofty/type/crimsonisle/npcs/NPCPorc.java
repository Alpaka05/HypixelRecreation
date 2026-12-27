package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCPorc extends CrimsonVillager {
    public NPCPorc() {
        super("<d>Porc", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-577, 118, -857),
                lines("Humm, the sound of fire...",
                        "Music to my ears.",
                        "Just listen to the fire with me, what a delightful melody.",
                        "I could stay here for hours just listening to this exquisite harmony."),
                lines("Shikshrishrikts...you know?"),
                lines("This is...magnificent..."),
                lines("Close your eyes and listen, it's so subtle and clean..."));
    }
}
