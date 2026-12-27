package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCYoink extends CrimsonVillager {
    public NPCYoink() {
        super("<d>Yoink", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-613.5, 123, -786.5),
                lines("I grow my own Nether Warts!",
                        "That way I can save a lot of money on food!"),
                lines("I like watching Nether Warts grow. If you look closely you can see it grow, I think."),
                lines("The house on the other side is also mine, that's what saving money does."));
    }
}
