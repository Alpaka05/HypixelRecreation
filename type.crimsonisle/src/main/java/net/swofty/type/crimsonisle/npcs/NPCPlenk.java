package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCPlenk extends CrimsonVillager {
    public NPCPlenk() {
        super("<d>Plenk", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-572.5, 118, -739.5),
                lines("Hello!",
                        "I'm a young and ambitious architect.",
                        "Let me know if you need a house, I'll quote you a price!"),
                lines("Clients? No, I never had any. But soon surely!"),
                lines("I designed my own house. You like?"));
    }
}
