package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCNall extends CrimsonVillager {
    public NPCNall() {
        super("<d>Nall", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-657.5, 107, -738.5),
                lines(),
                lines("What? I didn't say anything!",
                        "Stop spying on us...",
                        "You are intruding."));
    }
}
