package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCJine extends CrimsonVillager {
    public NPCJine() {
        super("<d>Jine", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-545.5, 119, -854.5),
                lines("The view from my window is amazing.",
                        "That's the main reason why I bought this place."),
                lines("<o>Sigh... <f>What a beautiful view..."));
    }
}
