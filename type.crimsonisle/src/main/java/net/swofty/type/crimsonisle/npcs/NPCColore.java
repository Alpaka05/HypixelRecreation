package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCColore extends CrimsonVillager {
    public NPCColore() {
        super("<5>Colore", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-131, 89, -711),
                lines("Welcome to the Tourist Office!",
                        "This town was built four centuries ago, or more!",
                        "Visitors come from all around the world to visit our <5>Cathedral<f>.",
                        "But maybe you are more interested in our famous floating water fountain?",
                        "Or the <9>Statue of the Hero<f>?",
                        "There is so much to see!"),
                lines("If you have any tourist-related questions, I'll be right here!"),
                lines("Enjoy your time in <5>Scarleton<f>!"));
    }
}
