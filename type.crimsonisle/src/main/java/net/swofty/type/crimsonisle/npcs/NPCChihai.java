package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCChihai extends CrimsonVillager {
    public NPCChihai() {
        super("<d>Chihai", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-604.5, 107, -861.5),
                lines("You are not from around here."),
                lines("My kids are a handful, but I love them so."),
                lines("Please don't play with my kids."));
    }
}
