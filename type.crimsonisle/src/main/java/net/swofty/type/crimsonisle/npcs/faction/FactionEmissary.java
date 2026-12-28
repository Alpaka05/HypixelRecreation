package net.swofty.type.crimsonisle.npcs.faction;

import net.minestom.server.coordinate.Pos;
import net.minestom.server.entity.EntityType;
import net.swofty.type.crimsonisle.gui.GUIFactionShop;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.generic.user.HypixelPlayer;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

public abstract class FactionEmissary extends CrimsonNpc {
    private final CrimsonFaction faction;
    private final DatapointToggles.Toggles.ToggleType spokenToggle;

    protected FactionEmissary(CrimsonFaction faction, EntityType type, Pos position,
                              DatapointToggles.Toggles.ToggleType spokenToggle) {
        super(faction.getColor() + faction.getDisplayName() + " Emissary", type, position);
        this.faction = faction;
        this.spokenToggle = spokenToggle;
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        SkyBlockPlayer player = (SkyBlockPlayer) event.player();
        if (isInDialogue(player)) return;

        if (CrimsonIsleService.getData(player).getFaction() != faction) {
            setDialogue(player, "outsider");
            return;
        }
        if (!player.getToggles().get(spokenToggle)) {
            setDialogue(player, "welcome").thenAccept(key -> {
                if (key != null) player.getToggles().set(spokenToggle, true);
            });
            return;
        }
        player.openView(new GUIFactionShop(faction, CrimsonIsleService.getData(player).getTier(faction)));
    }

    protected abstract String welcomeLine(HypixelPlayer player);

    protected abstract String purposeLine();

    @Override
    protected DialogueSet[] dialogues(HypixelPlayer player) {
        return new DialogueSet[]{
                lines("outsider", "You don't look like a " + faction.getDisplayName() + " to me!"),
                lines("welcome", welcomeLine(player), purposeLine(),
                        "You may need more reputation to unlock all of my supplies!")
        };
    }
}
