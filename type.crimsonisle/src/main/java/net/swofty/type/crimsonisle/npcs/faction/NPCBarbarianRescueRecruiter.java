package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;

public class NPCBarbarianRescueRecruiter extends RescueRecruiter {
    public NPCBarbarianRescueRecruiter() {
        super(CrimsonFaction.BARBARIAN, EntityType.PIGLIN, new Pos(-581.5, 100, -690.5));
    }
}
