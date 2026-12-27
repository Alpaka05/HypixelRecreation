package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCArbadak extends CrimsonVillager {
    public NPCArbadak() {
        super("<d>Arbadak", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-0.5, 93, -824.5),
                lines("Just because you don't understand something doesn't mean it's not possible!",
                        "Not even a century ago teleportation was thought to be impossible!",
                        "And you yourself are capable of telepathy and telekinesis, which nobody knew were even possible recently!",
                        "Oh, who are you?",
                        "Can you not disturb our conversation?"),
                lines("Don't disrespect your elders."),
                lines("Stop eavesdropping!!!"),
                lines("Please leave us alone."),
                lines("You are being very rude."));
    }
}
