package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.type.crimsonisle.kuudra.GUIKuudraTiers;
import net.swofty.type.generic.event.custom.NPCInteractEvent;
import net.swofty.type.skyblockgeneric.crimson.KuudraProgress;
import net.swofty.type.skyblockgeneric.item.set.KuudraTier;

/** Takes players who have beaten Kuudra once to the tier of their choice. */
public class NPCCrag extends CrimsonNpc {
    public NPCCrag() {
        super("<c>Crag", CrimsonLook.PIGLIN, new Pos(-370.5, 114, -1038.5),
                player -> KuudraProgress.hasCompleted(player, KuudraTier.BASIC));
    }

    @Override
    public void onClick(NPCInteractEvent event) {
        event.player().openView(new GUIKuudraTiers());
    }
}
