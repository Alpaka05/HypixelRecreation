package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCKheharad extends CrimsonVillager {
    public NPCKheharad() {
        super("<5>Kheharad", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-111.5, 99, -827.5),
                lines(),
                lines("I don't have anything to sell you right now.",
                        "Come back later and I might be able to sell you something!"));
    }
}
