package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCStrux extends CrimsonVillager {
    public NPCStrux() {
        super("<d>Strux", CrimsonLook.PIGLIN, Town.DRAGONTAIL, new Pos(-596.5, 123, -845.5),
                lines("How did you manage to get in here???",
                        "Keep the trapdoors closed!",
                        "Magma Cube pets are forbidden in <2>Dragontail<f>!",
                        "Please don't tell anyone!!!"),
                lines("He's so cute when he sleeps. Or she? I don't even know."),
                lines("I don't know what I would do without <c>Maggie<f>."),
                lines("<c>Maggie <f>was so tiny when I got them, they grow up so fast."),
                lines("If anything happened to <c>Maggie <f>I would go nuts."));
    }
}
