package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCLys extends CrimsonVillager {
    public NPCLys() {
        super("<5>Lys", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-108.5, 99, -803.5),
                lines("I make cute lamps!",
                        "They emit light without any combustible.",
                        "Revolutionary!"));
    }
}
