package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCOffea extends CrimsonVillager {
    public NPCOffea() {
        super("<5>Offea", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-87.5, 93, -743.625),
                lines("Inhale...exhale...",
                        "I'm trying to gather enough courage to go upstairs.",
                        "This apartment is very cozy but it triggers something in me.",
                        "I think I might be claustrophobic."),
                lines("Alwin says we don't need more space, I wish I could agree..."),
                lines("My husband works all the time."));
    }
}
