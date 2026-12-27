package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCSeffea extends CrimsonVillager {
    public NPCSeffea() {
        super("<5>Seffea", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-139.125, 99, -816.3125),
                lines(),
                lines("I love <5>Rhanora's <f>cats, but she wont let me play with any of them!",
                        "I wonder if she will notice if one goes missing..."));
    }
}
