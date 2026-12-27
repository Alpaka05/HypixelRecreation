package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCRhanora extends CrimsonVillager {
    public NPCRhanora() {
        super("<5>Rhanora", CrimsonLook.ENCHANTRESS, Town.SCARLETON, new Pos(-143.5, 100, -828.5),
                lines(),
                lines("Do you like my cats?",
                        "My favorite cat? I love them all.",
                        "I like to study cats, and I think they sometimes study me.",
                        "I think all cats teleport to the same spiritual world when they dream.",
                        "Cats are the only known animals that are gifted with magic, except they are too lazy to use their powers.",
                        "My dear Leo is on his 9th life, I give him all the care in the world."));
    }
}
