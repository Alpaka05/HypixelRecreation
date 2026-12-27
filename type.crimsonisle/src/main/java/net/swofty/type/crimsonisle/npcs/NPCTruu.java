package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCTruu extends CrimsonVillager {
    public NPCTruu() {
        super("<d>Truu", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-613.5, 122, -765.5),
                lines("Why can't there be peace in the world?",
                        "I feel like people in power are so disconnected from reality.",
                        "The regular population just wants to have a calm and happy life.",
                        "Literally, who cares?"),
                lines("I'm sorry for venting, but is that even a hot take?"),
                lines("If the principal objective of a leader isn't the well being of their population, there is a problem."));
    }
}
