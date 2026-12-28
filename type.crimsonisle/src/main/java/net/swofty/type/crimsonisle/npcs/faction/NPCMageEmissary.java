package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;

public class NPCMageEmissary extends FactionEmissary {
    public NPCMageEmissary() {
        super(CrimsonFaction.MAGE, EntityType.PLAYER, new Pos(-131.5, 89, -722.5),
                DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_MAGE_EMISSARY);
    }

    @Override
    protected String welcomeLine(HypixelPlayer player) {
        return "Welcome new Faction Member!";
    }

    @Override
    protected String purposeLine() {
        return "I provide the faction with important items.";
    }
}
