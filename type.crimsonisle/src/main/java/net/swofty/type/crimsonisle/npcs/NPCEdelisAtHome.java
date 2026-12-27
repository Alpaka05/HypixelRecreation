package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;

public class NPCEdelisAtHome extends CrimsonVillager {
    public NPCEdelisAtHome() {
        super("<d>Edelis", CrimsonLook.ENCHANTRESS, null, new Pos(-92.5, 104, -821.5),
                _ -> IslandClock.isNight(),
                lines("There are three different beliefs among the <a>Taika<f>.",
                        "After we started learning magic centuries ago, most people stopped praying in the <5>Cathedral<f>.",
                        "They were too busy to learn and create new spells, and even turned the <5>Cathedral <f>into an Academy.",
                        "Those people will say that they believe in knowledge and magic.",
                        "Some others still believe that it was our prayers that gave us our powers.",
                        "They believe it was the Sky's plan to make us independent through <a>Sulphur<f>, and that the Sky is good and fair.",
                        "And finally there are still very few people like me, who hold their faith in the <9>Hero<f>.",
                        "The Hero was humble, yet they saved us all from doom."),
                lines("I'm trying to sleep."),
                lines("It is very late."));
    }
}
