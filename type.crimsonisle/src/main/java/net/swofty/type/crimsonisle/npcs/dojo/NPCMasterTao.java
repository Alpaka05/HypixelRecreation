package net.swofty.type.crimsonisle.npcs.dojo;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.gui.GUIDojoChallenges;
import net.swofty.type.crimsonisle.npcs.faction.CrimsonNpc;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.crimson.DojoBelt;
import net.swofty.type.skyblockgeneric.data.datapoints.DatapointCrimsonIsle.CrimsonIsleData;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public class NPCMasterTao extends CrimsonNpc {
    public NPCMasterTao() {
        super("<6>Master Tao", EntityType.PLAYER, new Pos(-234, 108, -602));
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player) || player.isInChallenge()) return;

        if (player.getToggles().get(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_MASTER_TAO)) {
            player.openView(new GUIDojoChallenges());
            return;
        }
        setDialogue(player, "first-meeting").thenAccept(key -> {
            if (key == null) return;
            player.getToggles().set(DatapointToggles.Toggles.ToggleType.HAS_SPOKEN_TO_MASTER_TAO, true);
            CrimsonIsleData data = CrimsonIsleService.getData(player);
            if (!data.getClaimedBelts().add(DojoBelt.WHITE)) return;
            CrimsonIsleService.save(player, data);
            player.addAndUpdateItem(DojoBelt.WHITE.getItem());
        });
    }

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("first-meeting",
                        "Who are you? Are you powerful?",
                        "Here is a little gift. Talk to me again if you want to take on my challenges!")
        };
    }
}
