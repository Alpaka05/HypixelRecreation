package net.swofty.type.backwaterbayou.gui;

import lombok.RequiredArgsConstructor;
import net.swofty.type.backwaterbayou.npcs.NPCRoddy;
import net.swofty.type.generic.data.datapoints.DatapointToggles;
import net.swofty.type.skyblockgeneric.item.components.FishingRodPartComponent;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;

@RequiredArgsConstructor
public class GUIFishingRodParts extends net.swofty.type.skyblockgeneric.gui.inventories.fishing.GUIFishingRodParts {
    private final NPCRoddy roddy;

    @Override
    protected void onPartApplied(SkyBlockPlayer player, FishingRodPartComponent part) {
        var toggles = player.getToggles();
        if (part.isBayouTreasureToJunk() && !toggles.get(DatapointToggles.Toggles.ToggleType.HAS_APPLIED_JUNK_SINKER)) {
            toggles.set(DatapointToggles.Toggles.ToggleType.HAS_APPLIED_JUNK_SINKER, true);
            roddy.setDialogue(player, "junk-sinker-applied");
        }
    }
}
