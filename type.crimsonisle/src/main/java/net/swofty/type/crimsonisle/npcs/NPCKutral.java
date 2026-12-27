package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCKutral extends CrimsonVillager {
    public NPCKutral() {
        super("<d>Kutral", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-658.5, 107, -741.5),
                lines(),
                lines("Are you selling something?",
                        "No, forget what I just said."));
    }
}
