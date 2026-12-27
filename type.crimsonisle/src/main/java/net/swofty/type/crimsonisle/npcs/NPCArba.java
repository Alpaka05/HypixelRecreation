package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCArba extends CrimsonVillager {
    public NPCArba() {
        super("<d>Arba", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-3.5, 93, -820.5),
                lines("This is absurd!",
                        "Everyone knows time travel is a myth!",
                        "Excuse me, can't you see we are trying to have a conversation here?"),
                lines("Please leave us alone!"));
    }
}
