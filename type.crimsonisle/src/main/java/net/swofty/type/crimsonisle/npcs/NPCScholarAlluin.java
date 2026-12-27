package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCScholarAlluin extends CrimsonVillager {
    public NPCScholarAlluin() {
        super("<5>Scholar Alluin", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-15.5, 114, -915.5),
                lines(),
                lines("We store a great deal of knowledge about the history of this island in this <5>Cathedral<f>.",
                        "Every single book is imbued so that only true mages can pull them out.",
                        "Even if you possessed that power, I doubt someone like you could read our texts."));
    }
}
