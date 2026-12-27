package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCMazakala extends CrimsonVillager {
    public NPCMazakala() {
        super("<d>Mazakala", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-3.5, 93, -824.5),
                lines("Nonsense...",
                        "The appearance of that strange disturbance on the nearby island might have nothing to do with time travel.",
                        "That doesn't mean we should ignore it, someone needs to...",
                        "Can't you see we are busy?"),
                lines("Don't disrespect your elders."),
                lines("Stop eavesdropping!!!"),
                lines("Please leave us alone."),
                lines("You are being very rude."));
    }
}
