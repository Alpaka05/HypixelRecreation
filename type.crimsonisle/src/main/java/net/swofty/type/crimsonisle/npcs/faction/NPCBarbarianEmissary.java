package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;

public class NPCBarbarianEmissary extends FactionEmissary {
    public NPCBarbarianEmissary() {
        super(CrimsonFaction.BARBARIAN, EntityType.PIGLIN, new Pos(-580.5, 99, -710.5),
                DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_BARBARIAN_EMISSARY);
    }

    @Override
    protected String welcomeLine(HypixelPlayer player) {
        String name = player == null ? "adventurer" : player.getUsername();
        return "Welcome to the Barbarian Faction, " + name + "!";
    }

    @Override
    protected String purposeLine() {
        return "I provide the Piglins with important items.";
    }
}
