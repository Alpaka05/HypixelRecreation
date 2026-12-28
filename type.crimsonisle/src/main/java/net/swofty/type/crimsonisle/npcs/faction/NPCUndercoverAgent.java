package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCUndercoverAgent extends CrimsonNpc {
    public NPCUndercoverAgent() {
        super("<e>Undercover Agent", EntityType.PLAYER, player -> {
            RescueMission mission = RescueMission.of(player);
            return mission == null ? RescueMission.CATHEDRAL_AGENT : mission.getAgentPosition();
        }, player -> RescueMission.of(player) != null);
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        RescueMission mission = RescueMission.of(player);
        if (mission == null || isInDialogue(player)) return;

        if (mission.isActive()) {
            setDialogue(player, "cancel").thenRun(() -> RescueMission.abandon(player));
            return;
        }
        setDialogue(player, "briefing").thenAccept(key -> {
            if (key != null) mission.begin();
        });
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        String name = player == null ? "adventurer" : player.getUsername();
        return new DialogueSet[]{
                lines("briefing",
                        "Pst, hey " + name + "! You must be the one they sent to get our guy back.",
                        "Here's what you need to do.",
                        "You need to sneak through this area and avoid the guards.",
                        "You need to stay out of their sight.",
                        "They also have remarkable hearing. Sneaking will be much harder for them to detect than sprinting.",
                        "If it's too dangerous for you, tell me.",
                        "Good luck out there!"),
                lines("cancel",
                        "It's too dangerous for you?",
                        "Oh well, we'll find someone else. Leave before you're captured too.")
        };
    }
}
