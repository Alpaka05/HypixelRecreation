package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;

public class NPCMageRescueRecruiter extends RescueRecruiter {
    public NPCMageRescueRecruiter() {
        super(CrimsonFaction.MAGE, EntityType.PLAYER, new Pos(-120.5, 92, -751.5));
    }
}
