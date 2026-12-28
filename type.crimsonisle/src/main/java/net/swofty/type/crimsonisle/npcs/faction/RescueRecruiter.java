package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.faction.RescueMission;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.FactionQuest;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public abstract class RescueRecruiter extends CrimsonNpc {
    private final CrimsonFaction faction;

    protected RescueRecruiter(CrimsonFaction faction, EntityType type, Pos position) {
        super("<e>Rescue Recruiter", type, _ -> position,
                player -> CrimsonIsleService.getActiveRescue(player) != null);
        this.faction = faction;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        FactionQuest quest = CrimsonIsleService.getActiveRescue(player);
        if (CrimsonIsleService.getData(player).getFaction() != faction) {
            setDialogue(player, "outsider");
        } else if (quest == null || quest.getFaction() != faction) {
            setDialogue(player, "enemy");
        } else if (RescueMission.of(player) != null) {
            setDialogue(player, "started");
        } else {
            setDialogue(player, "recruit").thenAccept(key -> {
                if (key != null) RescueMission.brief(player, quest);
            });
        }
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("outsider", "You look suspicious. I have my eyes on you..."),
                lines("enemy", "You have a rescue with the enemy? I KNEW they were spying on us!"),
                lines("started", "Thank you for your help! Go see the Undercover Agent for details."),
                lines("recruit", "You want to help us rescue a hostage from those filthy brutes over there?",
                        faction == CrimsonFaction.BARBARIAN
                                ? "Perfect! Go see our Undercover Agent at the Cathedral area in Mage territory to get started."
                                : "Perfect! Go see our Undercover Agent at the The Bastion area in Barbarian territory to get started.")
        };
    }
}
