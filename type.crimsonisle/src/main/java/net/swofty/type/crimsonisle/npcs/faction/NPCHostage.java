package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCHostage extends CrimsonNpc {
    public NPCHostage() {
        super("<e>Hostage", EntityType.VILLAGER, player -> {
            RescueMission mission = RescueMission.of(player);
            return mission == null ? Pos.ZERO : mission.getHostagePosition();
        }, player -> {
            RescueMission mission = RescueMission.of(player);
            return mission != null && mission.isActive();
        });
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        RescueMission.rescue((SkyBlockPlayer) event.player());
    }
}
