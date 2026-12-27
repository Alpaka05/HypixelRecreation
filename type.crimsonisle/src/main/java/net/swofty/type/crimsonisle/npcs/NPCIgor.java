package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCIgor extends CrimsonVillager {
    public NPCIgor() {
        super("<c>Igor", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-549.5, 98, -707.5),
                lines("Welcome to my humble workshop, <7>[player]<f>!",
                        "I will <a>upgrade <f>and <a>salvage <f>items for a cost!"));
    }
}
