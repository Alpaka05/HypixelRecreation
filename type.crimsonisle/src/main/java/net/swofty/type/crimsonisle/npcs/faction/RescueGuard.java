package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.generic.entity.npc.HypixelNPC;
import net.swofty.type.generic.event.custom.NPCInteractEvent;

import java.util.ArrayList;
import java.util.List;

public class RescueGuard extends CrimsonNpc {
    private RescueGuard(String name, EntityType type, Pos position) {
        super(name, type, _ -> position, player -> {
            RescueMission mission = RescueMission.of(player);
            return mission != null && mission.isActive() && mission.getGuards().contains(position);
        });
    }

    public static List<HypixelNPC> createAll() {
        List<HypixelNPC> guards = new ArrayList<>();
        RescueMission.CATHEDRAL_GUARDS.forEach(position ->
                guards.add(new RescueGuard("<5>Mage Guard", EntityType.PLAYER, position)));
        RescueMission.BASTION_GUARDS.forEach(position ->
                guards.add(new RescueGuard("<c>Piglin Guard", EntityType.PIGLIN, position)));
        return guards;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
    }
}
