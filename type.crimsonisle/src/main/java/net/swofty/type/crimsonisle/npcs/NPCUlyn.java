package net.swofty.type.crimsonisle.npcs;

import net.minestom.server.coordinate.Pos;
import net.swofty.commons.skyblock.item.ItemType;
import net.swofty.type.crimsonisle.gui.GUIShopMaterials;
import net.swofty.type.skyblockgeneric.crimson.CrimsonFaction;
import net.swofty.type.skyblockgeneric.crimson.CrimsonIsleService;
import net.swofty.type.skyblockgeneric.user.SkyBlockPlayer;
import net.swofty.type.skyblockgeneric.mission.missions.crimsonisle.MissionTalkToVillagers.Town;

public class NPCUlyn extends CrimsonVillager {
    public NPCUlyn() {
        super("<5>Ulyn", CrimsonLook.WIZARD, Town.SCARLETON, new Pos(-125.5, 99, -783.5),
                lines());
    }

    @Override
    protected void onTalk(SkyBlockPlayer player) {
        if (CrimsonIsleService.getData(player).getFaction() != CrimsonFaction.MAGE) {
            setRandomDialogue(player, "refusal-", REFUSALS.length);
            return;
        }
        player.openView(new GUIShopMaterials("Ulyn", ItemType.MYCELIUM));
    }
}
